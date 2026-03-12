package com.github.izerui.devops.support;

import com.github.izerui.devops.context.RequestContext;
import io.fabric8.kubernetes.client.KubernetesClient;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;

public enum KindEnum {
    Secret,
//    Application {
//        // Application 非默认支持类型，故按resource内容直接发布
//        @Override
//        public void apply(KubernetesClient client, RequestContext request, String yamlContent) throws IOException {
//            client.resource(yamlContent).createOrReplace();
//        }
//    },
    Deployment {
        @Override
        public void deleteOldVersion(KubernetesClient client, RequestContext request) {
            // 删除非当前版本的其他同名应用
            client.apps().deployments().inNamespace(request.getCluster().getSpace()).withLabel("app", request.getApp().getName()).withoutLabel("version", request.getApp().getVersion()).delete();
        }
    },
    Service,
    Ingress,
    PersistentVolumeClaim,
    CronJob,
    StatefulSet,
    DaemonSet,
    ConfigMap;

    public void deleteOldVersion(KubernetesClient client, RequestContext request) {
    }

    public void apply(KubernetesClient client, RequestContext request, String yamlContent) throws IOException {
        client.load(new ByteArrayInputStream(yamlContent.getBytes(StandardCharsets.UTF_8))).createOrReplace();
    }
}
