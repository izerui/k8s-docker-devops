package k8s;

import com.github.izerui.devops.support.impl.AwsOauthTokenProvider;
import io.fabric8.kubernetes.api.model.Node;
import io.fabric8.kubernetes.api.model.NodeList;
import io.fabric8.kubernetes.client.Config;
import io.fabric8.kubernetes.client.ConfigBuilder;
import io.fabric8.kubernetes.client.DefaultKubernetesClient;
import io.fabric8.kubernetes.client.KubernetesClient;
import org.junit.jupiter.api.Test;
import software.amazon.awssdk.regions.Region;

import static com.github.izerui.devops.support.impl.AwsOauthTokenProvider.*;

public class K8sXjpTests {

    @Test
    public void test01() {
        Config config = new ConfigBuilder()
                .withMasterUrl("https://114DF12AF4B6D427015C35479BE1D489.gr7.ap-southeast-1.eks.amazonaws.com")
                .withUsername("AWS")
                .withOauthToken(AwsOauthTokenProvider.getOauthToken(
                        STS_ENDPOINT,
                        REGION,
                        CLUSTER_NAME,
                        ACCESS_KEY_ID,
                        SECRET_ACCESS_KEY
                ))
                .withCaCertData("LS0tLS1CRUdJTiBDRVJUSUZJQ0FURS0tLS0tCk1JSURCVENDQWUyZ0F3SUJBZ0lJV0JoUG5aQ0wveG93RFFZSktvWklodmNOQVFFTEJRQXdGVEVUTUJFR0ExVUUKQXhNS2EzVmlaWEp1WlhSbGN6QWVGdzB5TXpFeU1qSXhOVEl5TWpOYUZ3MHpNekV5TVRreE5USTNNak5hTUJVeApFekFSQmdOVkJBTVRDbXQxWW1WeWJtVjBaWE13Z2dFaU1BMEdDU3FHU0liM0RRRUJBUVVBQTRJQkR3QXdnZ0VLCkFvSUJBUURSRzY5SVhlTldObExHTGh5TlRNbGRWcEtlOWorYW5oWE90eVFFOEZ3cksySUc4cXFiQTMxQ3dxWGYKMEtHdVlYdXNsTktwYW5qRm5vYmMzWWt3MWprNmZPdy9QT3YyZGljbFN3NDUrVEdmaG8rMXloOUlRNWpLZitsTwpaZm1BZU1MVzBVQk5sS05KY0trTVNzajdTOUJSNE4yY0FDR0ZpNUFBM2dqUGxHaHhEcGRsU2RDdkxDdG1mejZKCjNXK3J2QjgrYm01RmR0aVU4eUVldHhsenV1QVVQaWI5M2ZxcmFvdFEvVjJCUHNOZ3BHLzVHQURKRkdqMmxndnQKenNUWi84SzdIQUc0QWg3RVdkMzVudUtVZE5wSVNHeithQ0FpemtaTHFCZHlxTGw0TTd2YURnQjJ2eUtaaTYvSApMekVmbjNUenZMVHd0NmpwYUU1TDBJVDg0UUJsQWdNQkFBR2pXVEJYTUE0R0ExVWREd0VCL3dRRUF3SUNwREFQCkJnTlZIUk1CQWY4RUJUQURBUUgvTUIwR0ExVWREZ1FXQkJUbCtmcURVN3kzTkhHWmdnZmU3YlZXNExoRmJqQVYKQmdOVkhSRUVEakFNZ2dwcmRXSmxjbTVsZEdWek1BMEdDU3FHU0liM0RRRUJDd1VBQTRJQkFRQVFkWXlzQ1g4aAp3STVjMmlrMEJHWFR5QmxxNjUvRTM4dTNFdXBXcXRZeTc2RThUUlgySC90UG9mNXRYMVRwQnc4TVZkUmxpTDMyCmRZL1VSM0w4dnZuRzZQUjdXSHhTQmwxdXZJQ25YV2d6azNmYWZjMXg4TXkzVUQ4VDVBMTZLOXZvbWRnT044K2QKTi9DamkrSEdYL2Fud0Q5Y2x3anBtRGFDdGl2UlltUTJhQ0w1MHMrQjlHa1VmNnl6c2JicGVOWi81M0ZaMWt4Ugo0dFcwQThYMXZIdXBTUXZ4YVA4LzJ2bWIxUjlyY1lwa0x4bmJFRkM0K2JMLy9VS2pMWHdaQWFCQWprVW9pMzNtClcyR00rZWNES2RHYzUrWkFNRFRpdkFPa0ZZSFFVQkcvZjZJdlUvSnJIQ1lhWi9NUm0ya09BbXZUTEFkL1RRWWkKbDlKWENWMUg2enNaCi0tLS0tRU5EIENFUlRJRklDQVRFLS0tLS0K")
                .build();

        try (KubernetesClient client = new DefaultKubernetesClient(config)) {
            NodeList list = client.nodes().list();
            for (Node item : list.getItems()) {
                System.out.println(item.getMetadata().getName());
            }
        }

    }


}
