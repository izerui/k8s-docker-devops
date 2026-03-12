package com.github.izerui.devops.handler;

import com.github.izerui.devops.context.RequestContext;
import com.github.izerui.devops.context.YamlContext;
import com.github.izerui.devops.support.ClusterFactory;
import com.github.izerui.devops.support.ColorOutput;
import com.github.izerui.devops.support.ICluster;
import com.github.izerui.devops.support.RepositoryManager;
import io.fabric8.kubernetes.client.Config;
import io.fabric8.kubernetes.client.DefaultKubernetesClient;
import io.fabric8.kubernetes.client.KubernetesClient;

import java.util.List;

/**
 * @author liuyuhua
 */
public class K8sHandler extends AbstraceHandler {

    private boolean apply;

    public K8sHandler() {
        this(true);
    }

    public K8sHandler(boolean apply) {
        this.apply = apply;
    }

    @Override
    public boolean process(RequestContext request, HandlerChain chain) throws Exception {
        RepositoryManager repositoryManager = request.getRepositoryManager();
        List<YamlContext> yamlContexts = repositoryManager.getYamlContexts(request);
        if (yamlContexts.isEmpty()) {
            chain.println(ColorOutput.BRIGHT_RED("[ERROR] 没有找到对应的yaml文件"));
            return false;
        }
        for (YamlContext yamlContext : yamlContexts) {
            chain.println(ColorOutput.BLUE("---" + "\n" + yamlContext.getRenderContent()));
        }
        if (!apply) {
            return false;
        }
        ICluster cluster = ClusterFactory.getCluster(request.getCluster().getName());
        Config config = cluster.getConfig(request);
        try (KubernetesClient client = new DefaultKubernetesClient(config)) {
            cluster.preCreateOrReplace(request, client);
            for (YamlContext yamlContext : yamlContexts) {
                cluster.createOrReplace(yamlContext, request, client);
            }
            cluster.afterCreateOrReplace(request, client);
        }
        chain.println(ColorOutput.GREEN("[success] kubernetes应用更新成功"));
        return true;
    }
}
