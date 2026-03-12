package com.github.izerui.devops.support;

import java.util.List;
import java.util.ServiceLoader;
import java.util.stream.Collectors;

/**
 * 集群工厂类
 */
public class ClusterFactory {

    private final static List<ICluster> CLUSTERS;

    static {
        ServiceLoader<ICluster> load = ServiceLoader.load(ICluster.class);
        CLUSTERS = load.stream().map(clusterProvider -> clusterProvider.get()).collect(Collectors.toList());
    }

    private ClusterFactory() {
    }

    public static ICluster getCluster(String clusterName) {
        ICluster cluster = CLUSTERS.stream()
                .filter(ic -> ic.getName().equals(clusterName))
                .findFirst()
                .orElseThrow();
        return cluster;
    }
}
