package com.github.izerui.devops.support.impl;

import com.github.izerui.devops.context.RequestContext;
import com.github.izerui.devops.support.ICluster;
import io.fabric8.kubernetes.client.Config;
import lombok.extern.slf4j.Slf4j;

@Slf4j
public class AliyunCluster implements ICluster {
    @Override
    public Config getConfig(RequestContext request) {
        return Config.fromKubeconfig(request.getRepositoryManager().getK8sConfigContent(request));
    }

    @Override
    public String getName() {
        return "aliyun";
    }

}
