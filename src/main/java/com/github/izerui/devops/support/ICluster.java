package com.github.izerui.devops.support;

import com.github.izerui.devops.context.RequestContext;
import com.github.izerui.devops.context.YamlContext;
import io.fabric8.kubernetes.client.Config;
import io.fabric8.kubernetes.client.KubernetesClient;

import java.io.IOException;

public interface ICluster {
    /**
     * 获取集群的配置信息
     *
     * @param request
     * @return
     */
    Config getConfig(RequestContext request);

    /**
     * 集群的名字
     *
     * @return
     */
    String getName();

    default void preCreateOrReplace(RequestContext request, KubernetesClient client) {
    }

    /**
     * 更新集群
     *
     * @param yamlContext
     * @param request
     * @param client
     * @throws IOException
     */
    default void createOrReplace(YamlContext yamlContext, RequestContext request, KubernetesClient client) throws IOException {
        // 不再删除就版本的app， 改为人为手动滚动更新，否则容易导致线上服务不稳定，而且为了支持灰度发布，必须注释掉。
//        yamlContext.getKind().deleteOldVersion(client, request);
        yamlContext.getKind().apply(client, request, yamlContext.getRenderContent());
    }

    default void afterCreateOrReplace(RequestContext request, KubernetesClient client) {
    }
}
