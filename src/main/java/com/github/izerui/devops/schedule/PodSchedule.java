package com.github.izerui.devops.schedule;

import com.github.izerui.devops.context.DevopsProperties;
import com.github.izerui.devops.support.impl.GitRepositoryManager;
import com.github.izerui.devops.support.impl.HandlebarsStringRenderer;
import com.google.common.base.Predicates;
import io.fabric8.kubernetes.api.model.Pod;
import io.fabric8.kubernetes.api.model.PodList;
import io.fabric8.kubernetes.client.Config;
import io.fabric8.kubernetes.client.DefaultKubernetesClient;
import io.fabric8.kubernetes.client.dsl.NonNamespaceOperation;
import io.fabric8.kubernetes.client.dsl.PodResource;
import lombok.extern.slf4j.Slf4j;
import org.joda.time.DateTime;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.function.Predicate;
import java.util.stream.Collectors;

@Component
@Slf4j
public class PodSchedule {

    @Autowired
    private DevopsProperties properties;

    @Scheduled(fixedDelay = 30 * 60 * 1000)
    public void deleteInvalidPod() {
        GitRepositoryManager repositoryManager = new GitRepositoryManager(properties, new HandlebarsStringRenderer());
        String k8sConfigContent = repositoryManager.getK8sConfigContent("local");
        Config kubeconfig = Config.fromKubeconfig(k8sConfigContent);
        DefaultKubernetesClient client = new DefaultKubernetesClient(kubeconfig);
        client.namespaces().list().getItems().forEach(namespace -> {
            String nameSpace = namespace.getMetadata().getLabels().get("kubesphere.io/workspace");
            if (nameSpace != null) {
                NonNamespaceOperation<Pod, PodList, PodResource<Pod>> podOps = client.pods().inNamespace(nameSpace);
                PodList podList = podOps.list();
                Predicate<Pod> predicate = Predicates
                        .<Pod>and(pod -> pod.getMetadata().getDeletionTimestamp() != null)
                        .<Pod>and(pod -> {
                            DateTime deleteTime = DateTime.parse(pod.getMetadata().getDeletionTimestamp());
                            return deleteTime.plusMinutes(10).isBeforeNow();
                        });
                Predicate<Pod> podPredicate = predicate.or(input -> "Evicted".equals(input.getStatus().getReason()));
                List<Pod> collect = podList.getItems().stream().filter(pod -> podPredicate.test(pod)).collect(Collectors.toList());
                for (Pod pod : collect) {
                    Boolean delete = podOps.withName(pod.getMetadata().getName()).withGracePeriod(0).delete();
                    if (delete) {
                        log.info("强制删除过期的pod: {} namespace: {}", pod.getMetadata().getName(), namespace);
                    }
                }
            }
        });
    }
}
