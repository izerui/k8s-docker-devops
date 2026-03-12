package com.github.izerui.devops;

import com.github.izerui.devops.context.DevopsProperties;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.junit4.SpringRunner;
import software.amazon.awssdk.auth.credentials.AwsBasicCredentials;
import software.amazon.awssdk.regions.Region;
import software.amazon.awssdk.services.eks.EksClient;

/**
 * @author liuyuhua
 * @date 2022/4/8
 */
@SpringBootTest
public class EksTests {

    @Autowired
    private DevopsProperties properties;

    @Test
    public void getEksToken() {
        DevopsProperties.Registry registry = properties.getRegistry("local");
        String appId = registry.getUsername();
        String secret = registry.getPassword();
        EksClient eksClient = EksClient.builder()
                .region(Region.CN_NORTHWEST_1)
                .credentialsProvider(() -> AwsBasicCredentials.create(appId, secret))
                .build();
    }
}
