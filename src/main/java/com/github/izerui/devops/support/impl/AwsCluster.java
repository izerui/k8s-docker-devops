package com.github.izerui.devops.support.impl;

import com.github.izerui.devops.context.RequestContext;
import com.github.izerui.devops.support.ICluster;
import com.github.izerui.devops.support.RepositoryManager;
import io.fabric8.kubernetes.client.Config;
import io.fabric8.kubernetes.client.ConfigBuilder;
import lombok.extern.slf4j.Slf4j;
import software.amazon.awssdk.auth.credentials.AwsBasicCredentials;
import software.amazon.awssdk.auth.signer.Aws4Signer;
import software.amazon.awssdk.auth.signer.params.Aws4PresignerParams;
import software.amazon.awssdk.http.SdkHttpFullRequest;
import software.amazon.awssdk.http.SdkHttpMethod;
import software.amazon.awssdk.regions.Region;

import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.util.Base64;

@Slf4j
public class AwsCluster implements ICluster {

    @Override
    public Config getConfig(RequestContext request) {
        RepositoryManager repositoryManager = request.getRepositoryManager();
        // pod:   /var/run/secrets/kubernetes.io/serviceaccount/ca.crt
        String cacertData = repositoryManager.getK8sCacertData(request);
        return new ConfigBuilder()
                .withMasterUrl(request.getProperties().getAws().getEksEndPoint())
                .withUsername("AWS")
                .withOauthToken(getToken(request))
                .withCaCertData(cacertData)
                .build();
    }


    /**
     * 获取操作eks集群的token
     * https://medium.com/@rschoening/eks-client-authentication-f17f39228dc
     *
     * @return
     */
    public String getToken(RequestContext request) {
        try {
            URI uri = new URI("https", String.format("sts.%s.amazonaws.com.cn", Region.CN_NORTHWEST_1.id()), "/", null);
            SdkHttpFullRequest requestToSign = SdkHttpFullRequest
                    .builder()
                    .method(SdkHttpMethod.GET)
                    // https://docs.amazonaws.cn/aws/latest/userguide/endpoints-Ningxia.html
                    .uri(uri)
                    .appendHeader("x-k8s-aws-id", request.getProperties().getAws().getEksName())
                    .appendRawQueryParameter("Action", "GetCallerIdentity")
                    .appendRawQueryParameter("Version", "2011-06-15")
                    .build();

            ZoneId zoneId = ZoneId.of("UTC");
            ZonedDateTime now = ZonedDateTime.ofInstant(Instant.now(), zoneId);
            ZonedDateTime expirationDate = ZonedDateTime.ofInstant(now.plusSeconds(60).toInstant(), zoneId);
            Aws4PresignerParams presignerParams = Aws4PresignerParams.builder()
                    .awsCredentials(AwsBasicCredentials.create(request.getProperties().getAws().getAppId(), request.getProperties().getAws().getAppSecret()))
                    .signingRegion(Region.CN_NORTHWEST_1)
                    .signingName("sts")
                    .expirationTime(expirationDate.toInstant())
                    .build();
            SdkHttpFullRequest signedRequest = Aws4Signer.create().presign(requestToSign, presignerParams);
            String encodedUrl = Base64.getUrlEncoder().withoutPadding().encodeToString(signedRequest.getUri().toString().getBytes(StandardCharsets.UTF_8));
            return ("k8s-aws-v1." + encodedUrl);
        } catch (Exception e) {
            String errorMessage = "A problem occurred generating an Eks authentication token for cluster: " + request.getProperties().getAws().getEksName();
            throw new RuntimeException(errorMessage, e);
        }
    }

    @Override
    public String getName() {
        return "aws";
    }

}
