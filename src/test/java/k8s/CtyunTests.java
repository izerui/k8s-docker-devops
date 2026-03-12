package k8s;

import io.fabric8.kubernetes.api.model.Node;
import io.fabric8.kubernetes.api.model.NodeList;
import io.fabric8.kubernetes.client.Config;
import io.fabric8.kubernetes.client.DefaultKubernetesClient;
import io.fabric8.kubernetes.client.KubernetesClient;
import org.apache.commons.io.FileUtils;
import org.junit.jupiter.api.Test;

import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;

public class CtyunTests {

    @Test
    public void test01() throws IOException {

        String file = FileUtils.readFileToString(new File("/Users/liuyuhua/IdeaProjects/k8s-docker-devops/src/test/resources/ctyun/config"), StandardCharsets.UTF_8);
        Config kubeconfig = Config.fromKubeconfig(file);

        try (KubernetesClient client = new DefaultKubernetesClient(kubeconfig)) {
            NodeList list = client.nodes().list();
            for (Node item : list.getItems()) {
                System.out.println(item.getMetadata().getName());
            }
        }

    }


}
