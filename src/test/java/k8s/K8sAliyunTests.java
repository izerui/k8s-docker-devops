package k8s;

import io.fabric8.kubernetes.api.model.Node;
import io.fabric8.kubernetes.api.model.NodeList;
import io.fabric8.kubernetes.client.Config;
import io.fabric8.kubernetes.client.DefaultKubernetesClient;
import io.fabric8.kubernetes.client.KubernetesClient;
import org.junit.jupiter.api.Test;
import org.springframework.core.io.ClassPathResource;
import org.springframework.util.FileCopyUtils;

import java.io.IOException;
import java.io.InputStreamReader;

public class K8sAliyunTests {

    @Test
    public void test01() throws IOException {

        ClassPathResource resource = new ClassPathResource("config_aliyun");

        String configContent = FileCopyUtils.copyToString(new InputStreamReader(resource.getInputStream()));

        Config config = Config.fromKubeconfig(configContent);

        try (KubernetesClient client = new DefaultKubernetesClient(config)) {
            NodeList list = client.nodes().list();
            for (Node item : list.getItems()) {
                System.out.println(item.getMetadata().getName());
            }
        }

    }


}
