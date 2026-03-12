package com.github.izerui.devops.support.impl;

import com.github.izerui.devops.context.DevopsProperties;
import com.github.izerui.devops.support.RegistryPasswordRewriter;
import org.apache.commons.codec.binary.Base64;
import org.apache.commons.lang3.StringUtils;
import org.springframework.util.Assert;
import software.amazon.awssdk.auth.credentials.AwsBasicCredentials;
import software.amazon.awssdk.regions.Region;
import software.amazon.awssdk.services.ecr.EcrClient;

import java.nio.charset.StandardCharsets;

/**
 * @author liuyuhua
 * @date 2022/4/7
 */
public class EcrNingXiaPasswordRewriter implements RegistryPasswordRewriter {

    @Override
    public void rewrite(DevopsProperties.Registry registry) {
        Region region = Region.CN_NORTHWEST_1;
        EcrClient client = EcrClient.builder()
                .region(region)
                .credentialsProvider(() -> AwsBasicCredentials.create(registry.getUsername(), registry.getPassword()))
                .build();
        String authorizationToken = client.getAuthorizationToken().authorizationData().get(0).authorizationToken();
        Assert.state(StringUtils.isNotBlank(authorizationToken), "未获取到有效的镜像上传token!");
        // {@see https://docs.aws.amazon.com/AWSJavaSDK/latest/javadoc/com/amazonaws/services/ecr/AmazonECRClient.html}
        String token = new String(Base64.decodeBase64(authorizationToken), StandardCharsets.UTF_8).split(":")[1];
        registry.setUsername("AWS");
        registry.setPassword(token);
    }
}
