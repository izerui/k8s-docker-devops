package k8s;

import com.google.common.base.Predicates;
import com.google.common.collect.Lists;
import io.fabric8.kubernetes.api.model.*;
import io.fabric8.kubernetes.api.model.apps.Deployment;
import io.fabric8.kubernetes.api.model.apps.DeploymentList;
import io.fabric8.kubernetes.client.Config;
import io.fabric8.kubernetes.client.DefaultKubernetesClient;
import io.fabric8.kubernetes.client.dsl.NonNamespaceOperation;
import io.fabric8.kubernetes.client.dsl.PodResource;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.io.FileUtils;
import org.apache.commons.lang3.StringUtils;
import org.joda.time.DateTime;
import org.junit.jupiter.api.Test;

import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.function.Predicate;
import java.util.stream.Collectors;

/**
 * @author liuyuhua
 * @date 2022/4/12
 */
@Slf4j
public class K8sTests {


    /**
     * 将dev 命名空间下的pod治理到 225上
     *
     * @throws IOException
     */
    @Test
    public void getDeployment() throws IOException {
        String file = FileUtils.readFileToString(new File("src/test/resources/config"), StandardCharsets.UTF_8);
        Config kubeconfig = Config.fromKubeconfig(file);
        DefaultKubernetesClient client = new DefaultKubernetesClient(kubeconfig);
        DeploymentList list = client.inNamespace("dev").apps().deployments().list();
        for (Deployment item : list.getItems()) {
            boolean frontType = Predicates.<Deployment>and(
                    input -> input.getSpec().getTemplate().getSpec().getVolumes().stream().anyMatch(volume -> volume.getName().equals("configuration"))
//                    input -> input.getMetadata().getName().equals("customer-supplier")
            ).test(item);
            if (frontType) {
                Map<String, String> labels = item.getSpec().getTemplate().getMetadata().getLabels();
                labels.remove("type");
                labels.put("language", "html");
                item.getSpec().getTemplate().getSpec().setAffinity(
                        new Affinity(
                                new NodeAffinity(null, new NodeSelector(
                                        Lists.newArrayList(
                                                new NodeSelectorTerm(
                                                        Lists.newArrayList(
                                                                new NodeSelectorRequirement("app-type", "In", Lists.newArrayList("front"))
                                                        ), null
                                                )
                                        )
                                )), null, null
                        )
                );
                item.getSpec().getTemplate().getSpec().setTolerations(
                        Lists.newArrayList(
                                new Toleration("NoSchedule", "app-type", "Equal", null, "front")
                        )
                );
                client.apps().deployments().createOrReplace(item);
                System.out.println(item.getMetadata().getName());
            }
        }

    }

    @Test
    public void testDeletePod() throws Exception {
        String file = FileUtils.readFileToString(new File("src/test/resources/config"), StandardCharsets.UTF_8);
        Config kubeconfig = Config.fromKubeconfig(file);
        DefaultKubernetesClient client = new DefaultKubernetesClient(kubeconfig);
        NonNamespaceOperation<Pod, PodList, PodResource<Pod>> podOps = client.pods().inNamespace("p3-dev");
        PodList podList = podOps.list();
        Predicate<Pod> predicate = Predicates
                .<Pod>and(pod -> pod.getMetadata().getDeletionTimestamp() != null)
                .<Pod>and(pod -> {
                    DateTime deleteTime = DateTime.parse(pod.getMetadata().getDeletionTimestamp());
                    return deleteTime.plusMinutes(10).isBeforeNow();
                });
        predicate = predicate.or(input -> "Evicted".equals(input.getStatus().getReason()));
        Predicate<Pod> finalPredicate = predicate;
        List<Pod> collect = podList.getItems().stream().filter(pod -> finalPredicate.test(pod)).collect(Collectors.toList());
        for (Pod pod : collect) {
            Boolean delete = podOps.withName(pod.getMetadata().getName()).withGracePeriod(0).delete();
            if (delete) {
                log.info("强制删除过期的pod: {}", pod.getMetadata().getName());
            }
        }
    }

    @Test
    public void testNamespace() throws IOException {
        String file = FileUtils.readFileToString(new File("src/test/resources/config"), StandardCharsets.UTF_8);
        Config kubeconfig = Config.fromKubeconfig(file);
        DefaultKubernetesClient client = new DefaultKubernetesClient(kubeconfig);
        client.namespaces().list().getItems().forEach(namespace -> {
            String workspaceLable = namespace.getMetadata().getLabels().get("kubesphere.io/workspace");
            System.out.println(workspaceLable);
        });
    }

    @Test
    public void updateAppRequestLimits() throws IOException {
        String namespace = "dev";
        String file = FileUtils.readFileToString(new File("src/test/resources/config"), StandardCharsets.UTF_8);
        Config kubeconfig = Config.fromKubeconfig(file);
        DefaultKubernetesClient client = new DefaultKubernetesClient(kubeconfig);
        client.apps().deployments().inNamespace(namespace).list().getItems().forEach(deployment -> {
            PodTemplateSpec template = deployment.getSpec().getTemplate();
            Map<String, String> labels = template.getMetadata().getLabels();
            if (labels != null) {
                String version = labels.get("version");
                String app = labels.get("app");
                ResourceRequirements resources = template.getSpec().getContainers().get(0).getResources();
                // 移除request请求cpu、内存数值
                if (resources.getRequests() != null) {
                    resources.getRequests().clear();
                }
                // 移除最大内存限制
                if (resources.getLimits() != null) {
                    resources.getLimits().clear();
                }
                // 设置节点选择器
                template.getSpec().setAffinity(
                        new Affinity(
                                new NodeAffinity() {{
                                    setRequiredDuringSchedulingIgnoredDuringExecution(new NodeSelector() {{
                                        setNodeSelectorTerms(new ArrayList<>() {{
                                            add(new NodeSelectorTerm() {{
                                                setMatchExpressions(new ArrayList<>() {{
                                                    add(new NodeSelectorRequirement("namespace", "In", List.of(namespace)));
                                                }});
                                            }});
                                        }});
                                    }});

                                    setPreferredDuringSchedulingIgnoredDuringExecution(
                                            new ArrayList<>() {{
                                                add(new PreferredSchedulingTerm(new NodeSelectorTerm(new ArrayList<>() {{
                                                    add(new NodeSelectorRequirement("app-type", "In", List.of(app)));
                                                }}, null), 100));
                                            }}
                                    );

                                }}
                                ,
                                null,
                                null)
                );
                template.getSpec().setTolerations(
                        new ArrayList<>() {{
                            add(new Toleration("NoSchedule", "namespace", "Equal", null, namespace));
                            add(new Toleration("NoSchedule", "app-type", "Equal", null, app));
                        }}
                );


                String language = labels.get("language");
                if (StringUtils.isBlank(language)) {
                    return;
                }
                switch (language) {
                    case "java":
                        log.info("开始更新java应用: " + app);
                        client.apps().deployments().createOrReplace(deployment);
                        break;
                    case "html":
                        log.info("开始更新html应用: " + app);
                        client.apps().deployments().createOrReplace(deployment);
                        break;
                    default:
                        break;
                }
            }
        });
    }


    @Test
    public void update() throws IOException {
        String namespace = "dev";
        String file = FileUtils.readFileToString(new File("src/test/resources/config"), StandardCharsets.UTF_8);
        Config kubeconfig = Config.fromKubeconfig(file);
        DefaultKubernetesClient client = new DefaultKubernetesClient(kubeconfig);
        client.apps().deployments().inNamespace(namespace).list().getItems().forEach(deployment -> {
            PodTemplateSpec template = deployment.getSpec().getTemplate();
            Map<String, String> labels = template.getMetadata().getLabels();
            if (labels != null) {
                String version = labels.get("version");
                String app = labels.get("app");
                ResourceRequirements resources = template.getSpec().getContainers().get(0).getResources();
                // 移除request请求cpu、内存数值
                if (resources.getRequests() != null) {
                    resources.getRequests().clear();
                }
                // 移除最大内存限制
                if (resources.getLimits() != null) {
                    resources.getLimits().clear();
                }
                // 设置节点选择器
                template.getSpec().setAffinity(
                        new Affinity(
                                new NodeAffinity() {{
                                    setRequiredDuringSchedulingIgnoredDuringExecution(new NodeSelector() {{
                                        setNodeSelectorTerms(new ArrayList<>() {{
                                            add(new NodeSelectorTerm() {{
                                                setMatchExpressions(new ArrayList<>() {{
                                                    add(new NodeSelectorRequirement("namespace", "In", List.of(namespace)));
                                                }});
                                            }});
                                        }});
                                    }});

                                    setPreferredDuringSchedulingIgnoredDuringExecution(
                                            new ArrayList<>() {{
                                                add(new PreferredSchedulingTerm(new NodeSelectorTerm(new ArrayList<>() {{
                                                    add(new NodeSelectorRequirement("app-type", "In", List.of(app)));
                                                }}, null), 100));
                                            }}
                                    );

                                }}
                                ,
                                null,
                                null)
                );
                template.getSpec().setTolerations(
                        new ArrayList<>() {{
                            add(new Toleration("NoSchedule", "namespace", "Equal", null, namespace));
                            add(new Toleration("NoSchedule", "app-type", "Equal", null, app));
                        }}
                );


                String language = labels.get("language");
                if (StringUtils.isBlank(language)) {
                    return;
                }
                switch (language) {
                    case "java":
                        log.info("开始更新java应用: " + app);
                        client.apps().deployments().createOrReplace(deployment);
                        break;
                    case "html":
                        log.info("开始更新html应用: " + app);
                        client.apps().deployments().createOrReplace(deployment);
                        break;
                    default:
                        break;
                }
            }
        });
    }

    @Test
    public void deleteStatus() throws IOException {
        String namespace = "test";
        String file = FileUtils.readFileToString(new File("src/test/resources/config"), StandardCharsets.UTF_8);
        Config kubeconfig = Config.fromKubeconfig(file);
        DefaultKubernetesClient client = new DefaultKubernetesClient(kubeconfig);
        for (Pod pod : client.pods().inNamespace(namespace).list().getItems()) {
            System.out.println(pod.getStatus().getQosClass());
        }
    }

    @Test
    public void testIngress() throws IOException {
        String fileToString = FileUtils.readFileToString(new File("/Users/serv/IdeaProjects/k8s-docker-devops/src/test/resources/dns_url.cfg"), StandardCharsets.UTF_8);
        fileToString = StringUtils.strip(fileToString);
        String[] strings = fileToString.split("<");

        List<Dns> dnsList = Arrays.stream(strings).map(string -> {
            String[] split = string.split(":");
            return new Dns(split[0], split[1]);
        }).collect(Collectors.toList());

        log.info("原始内容: {}", fileToString);
        String file = FileUtils.readFileToString(new File("src/test/resources/config"), StandardCharsets.UTF_8);
        Config kubeconfig = Config.fromKubeconfig(file);
        DefaultKubernetesClient client = new DefaultKubernetesClient(kubeconfig);
        client.inAnyNamespace().network().ingresses().list().getItems().forEach(ingress -> {
            ingress.getSpec().getRules().forEach(ingressRule -> {
                Dns dns = new Dns(ingressRule.getHost(), "YOUR_DNS_IP");
                if (!dnsList.contains(dns)) {
                    dnsList.add(dns);
                }
            });
        });
        String output = dnsList.stream().map(dns -> dns.getDns() + ":" + dns.getIp()).collect(Collectors.joining("<"));
        log.info("输出内容: {}", output + "<");
    }

    private class Dns {
        private String dns;
        private String ip;

        public Dns(String dns, String ip) {
            this.dns = dns;
            this.ip = ip;
        }

        public String getDns() {
            return dns;
        }

        public void setDns(String dns) {
            this.dns = dns;
        }

        public String getIp() {
            return ip;
        }

        public void setIp(String ip) {
            this.ip = ip;
        }

        @Override
        public boolean equals(Object obj) {
            return dns.equals(((Dns) obj).getDns());
        }
    }
}
