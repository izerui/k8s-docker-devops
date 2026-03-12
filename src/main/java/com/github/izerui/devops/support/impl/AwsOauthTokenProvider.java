package com.github.izerui.devops.support.impl;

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

public class AwsOauthTokenProvider {

    // choose from : https://docs.aws.amazon.com/zh_cn/IAM/latest/UserGuide/id_credentials_temp_enable-regions.html
    public final static String STS_ENDPOINT = "sts.ap-southeast-1.amazonaws.com";
    // region
    public final static Region REGION = Region.AP_SOUTHEAST_1;
    // your eks name
    public final static String CLUSTER_NAME = "YOUR_CLUSTER_NAME";
    // appkey
    public final static String ACCESS_KEY_ID = "YOUR_ACCESS_KEY_ID";
    // appsecret
    public final static String SECRET_ACCESS_KEY = "YOUR_SECRET_ACCESS_KEY";


    public static void main(String[] args) {
        System.out.println(getOauthToken(STS_ENDPOINT, REGION, CLUSTER_NAME, ACCESS_KEY_ID, SECRET_ACCESS_KEY));
    }

    /**
     * {@see https://github.com/aws/aws-sdk-java/issues/1795}
     *
     * @return eks oauthToken
     */
    public static String getOauthToken(String STS_ENDPOINT, Region region, String clusterName, String accessKeyId, String secretAccessKey) {
        try {
            URI uri = new URI("https", STS_ENDPOINT, "/", null);
            SdkHttpFullRequest requestToSign = SdkHttpFullRequest.builder().method(SdkHttpMethod.GET)
                    // https://docs.amazonaws.cn/aws/latest/userguide/endpoints-Ningxia.html
                    .uri(uri).appendHeader("x-k8s-aws-id", clusterName).appendRawQueryParameter("Action", "GetCallerIdentity").appendRawQueryParameter("Version", "2011-06-15").build();

            ZoneId zoneId = ZoneId.of("UTC");
            ZonedDateTime now = ZonedDateTime.ofInstant(Instant.now(), zoneId);
            ZonedDateTime expirationDate = ZonedDateTime.ofInstant(now.plusSeconds(60).toInstant(), zoneId);
            Aws4PresignerParams presignerParams = Aws4PresignerParams.builder().awsCredentials(AwsBasicCredentials.create(accessKeyId, secretAccessKey)).signingRegion(region).signingName("sts").expirationTime(expirationDate.toInstant()).build();
            SdkHttpFullRequest signedRequest = Aws4Signer.create().presign(requestToSign, presignerParams);
            String encodedUrl = Base64.getUrlEncoder().withoutPadding().encodeToString(signedRequest.getUri().toString().getBytes(StandardCharsets.UTF_8));
            return ("k8s-aws-v1." + encodedUrl);
        } catch (Exception e) {
            String errorMessage = "A problem occurred generating an Eks authentication token for cluster: " + clusterName;
            throw new RuntimeException(errorMessage, e);
        }
    }

}