package com.github.izerui.devops;

import com.github.izerui.devops.context.DevopsProperties;
import com.google.cloud.tools.jib.api.*;
import org.apache.commons.codec.binary.Base64;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.junit4.SpringRunner;
import software.amazon.awssdk.auth.credentials.AwsBasicCredentials;
import software.amazon.awssdk.regions.Region;
import software.amazon.awssdk.services.ecr.EcrClient;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Paths;
import java.util.concurrent.ExecutionException;

/**
 * @author liuyuhua
 * @date 2022/4/7
 */
@SpringBootTest
public class EcrTests {

    @Autowired
    private DevopsProperties properties;


    private String getToken() {
        String appId = properties.getRegistry("local").getUsername();
        String secret = properties.getRegistry("local").getPassword();
        Region region = Region.CN_NORTHWEST_1;
        EcrClient client = EcrClient.builder()
                .region(region)
                .credentialsProvider(() -> AwsBasicCredentials.create(appId, secret))
                .build();
        String authorizationToken = client.getAuthorizationToken().authorizationData().get(0).authorizationToken();
        String token = new String(Base64.decodeBase64(authorizationToken), StandardCharsets.UTF_8).split(":")[1];
        return token;
    }

    @Test
    public void testEcrToken() {
        String token = getToken();
        System.out.println(token);
    }

    @Test
    public void publish() throws InvalidImageReferenceException, CacheDirectoryCreationException, IOException, ExecutionException, InterruptedException, RegistryException {
        Jib.from(
                RegistryImage.named("ustc-edu-cn.mirror.aliyuncs.com/hengyunabc/arthas:latest")
        ).containerize(
                Containerizer.to(
                                RegistryImage.named("397211945973.dkr.ecr.cn-northwest-1.amazonaws.com.cn/demo/arthas:latest")
                                        .addCredential("AWS", getToken())
//                                RegistryImage.named("jhaij/arthas:latest")
//                                        .addCredential("jhaij", "Beijing.2008")

                        )
                        .setBaseImageLayersCache(Paths.get("/Users/liuyuhua/tmp/1"))
                        .setApplicationLayersCache(Paths.get("/Users/liuyuhua/tmp/2"))
        );
    }
}
