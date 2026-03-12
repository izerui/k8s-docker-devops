package com.github.izerui.devops.support.impl;

import com.github.izerui.devops.context.RequestContext;
import com.github.izerui.devops.support.ICluster;
import com.github.izerui.devops.support.RepositoryManager;
import io.fabric8.kubernetes.client.Config;
import io.fabric8.kubernetes.client.ConfigBuilder;
import lombok.extern.slf4j.Slf4j;
import software.amazon.awssdk.regions.Region;

import static com.github.izerui.devops.support.impl.AwsOauthTokenProvider.*;

@Slf4j
public class AwsXjpCluster implements ICluster {


    @Override
    public Config getConfig(RequestContext request) {
        RepositoryManager repositoryManager = request.getRepositoryManager();
        // pod:   /var/run/secrets/kubernetes.io/serviceaccount/ca.crt
        String cacertData = repositoryManager.getK8sCacertData(request);
        return new ConfigBuilder()
                .withMasterUrl("https://114DF12AF4B6D427015C35479BE1D489.gr7.ap-southeast-1.eks.amazonaws.com")
                .withUsername("AWS")
                .withOauthToken(AwsOauthTokenProvider.getOauthToken(
                        STS_ENDPOINT,
                        REGION,
                        CLUSTER_NAME,
                        ACCESS_KEY_ID,
                        SECRET_ACCESS_KEY
                ))
                .withCaCertData(cacertData)
                .build();
    }


    @Override
    public String getName() {
        return "awsxjp";
    }

}
