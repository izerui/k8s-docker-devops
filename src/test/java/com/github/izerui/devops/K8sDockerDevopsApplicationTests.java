package com.github.izerui.devops;

import io.fabric8.kubernetes.api.model.Node;
import io.fabric8.kubernetes.api.model.NodeList;
import io.fabric8.kubernetes.api.model.Pod;
import io.fabric8.kubernetes.client.Config;
import io.fabric8.kubernetes.client.ConfigBuilder;
import io.fabric8.kubernetes.client.DefaultKubernetesClient;
import io.fabric8.kubernetes.client.KubernetesClient;
import org.apache.commons.io.FileUtils;
import org.junit.jupiter.api.Test;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;

class K8sDockerDevopsApplicationTests {

    @Test
    void contextLoads1() throws IOException {

        Config config = new ConfigBuilder()
                .withMasterUrl("YOUR_K8S_MASTER_URL")
                .withOauthToken("YOUR_OAUTH_TOKEN")
                .withCaCertData("YOUR_CA_CERT")
                .build();
        KubernetesClient client = new DefaultKubernetesClient(config);
//        client.apps().deployments().inNamespace("test").withName("storehouse-api").delete();
//        client.load(new FileInputStream("/Users/liuyuhua/IdeaProjects/k8s-docker-devops/src/test/resources/Application.yaml")).createOrReplace();
//        client.resource(FileUtils.readFileToString(new File("/Users/liuyuhua/IdeaProjects/k8s-docker-devops/src/test/resources/Application.yaml"))).createOrReplace();
        NodeList list = client.nodes().list();
        for (Node item : list.getItems()) {
            System.out.println(item.getMetadata().getName());
        }

    }

    @Test
    void yunji() throws IOException {
        Config config = new ConfigBuilder()
                .withMasterUrl("YOUR_EKS_ENDPOINT")
                .withUsername("AWS")
                .withOauthToken("YOUR_OAUTH_TOKEN")
                .withCaCertData("YOUR_CA_CERT")
                .build();
        KubernetesClient client = new DefaultKubernetesClient(config);
        NodeList list = client.nodes().list();
        for (Node item : list.getItems()) {
            System.out.println(item.getMetadata().getName());
        }

        for (Pod item : client.pods().list().getItems()) {
            System.out.println(item.getMetadata().getName());
            if(item.getMetadata().getName().equals("rbac-api-79df4ddc45-f8xjx")){
                client.pods().delete(item);
            }
        }

    }

}
