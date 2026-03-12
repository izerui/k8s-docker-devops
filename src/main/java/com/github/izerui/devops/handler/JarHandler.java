package com.github.izerui.devops.handler;

import com.github.izerui.devops.context.DevopsProperties;
import com.github.izerui.devops.context.RequestContext;
import com.github.izerui.devops.support.ColorOutput;
import com.github.izerui.devops.support.TemplateStringRenderer;
import com.github.izerui.devops.support.TypeEnum;
import com.google.cloud.tools.jib.api.Containerizer;
import com.google.cloud.tools.jib.api.Jib;
import com.google.cloud.tools.jib.api.LogEvent;
import com.google.cloud.tools.jib.api.RegistryImage;
import com.google.cloud.tools.jib.api.buildplan.AbsoluteUnixPath;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;

import java.nio.file.Paths;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Slf4j
public class JarHandler extends AbstraceHandler implements Constants {

    @Override
    public boolean process(RequestContext request, HandlerChain chain) throws Exception {
        TemplateStringRenderer stringRenderer = request.getStringRenderer();
        // docker 启动command命令已经转交由Deployment.yaml中声明了，故这里的启动命令自动失效
        List<String> entrypoints = new ArrayList<>();
        entrypoints.add("/sbin/tini");
        entrypoints.add("--");
        entrypoints.add("java");
//        entrypoints.addAll(repositoryContext.getJavaOptions(request, chain));
        entrypoints.add("-jar");
        entrypoints.add("/data/java/" + request.getBuild().getFile().getName());
        DevopsProperties.Registry registry = request.getProperties().getRegistry(request.getCluster().getName());
        Jib
                .from(
                        RegistryImage
                                .named(JAR_BASE_IMAGE)
                                .named(request.getDockerImageUrl(Optional.ofNullable(request.getBuild().getBaseImage()).orElse(JAR_BASE_IMAGE)))
                                .addCredential(registry.getUsername(), registry.getPassword())
                )
                .addLayer(Arrays.asList(request.getBuild().getFile().toPath()), JAR_ROOT_PATH)
                .setWorkingDirectory(AbsoluteUnixPath.get(JAR_ROOT_PATH))
                .setCreationTime(Instant.now())
                .setEntrypoint(entrypoints.stream().filter(StringUtils::isNotEmpty).collect(Collectors.toList()))
                .setProgramArguments(request.getBuild().getArguments())
                .containerize(
                        Containerizer.to(
                                        RegistryImage.named(registry.getGroup() + "/" + request.getCluster().getSpace() + "/" + request.getApp().getName() + ":" + request.getBuild().getShortUuid())
                                                .addCredential(registry.getUsername(), registry.getPassword())
                                )
                                .setAllowInsecureRegistries(false)
                                .setAlwaysCacheBaseImage(true)
                                .setApplicationLayersCache(Paths.get(request.getProperties().getTmpdir() + "/tmp/cacheAbstractFuture"))
                                .setBaseImageLayersCache(Paths.get(request.getProperties().getTmpdir() + "/tmp/cacheAbstractFuture"))
                                .addEventHandler(LogEvent.class, logEvent -> chain.println((ColorOutput.CYAN(String.format("[%s] %s", logEvent.getLevel().name(), logEvent.getMessage()))))
                                ));
        chain.println(ColorOutput.GREEN("[success] 镜像上传成功!"));
        return true;
    }

    @Override
    public boolean isSupported(RequestContext request) {
        return request.getApp().getType().equals(TypeEnum.jar);
    }
}
