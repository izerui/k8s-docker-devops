package com.github.izerui.devops.handler;

import com.github.izerui.devops.context.DevopsProperties;
import com.github.izerui.devops.context.RequestContext;
import com.github.izerui.devops.support.ColorOutput;
import com.github.izerui.devops.support.TAR;
import com.github.izerui.devops.support.TemplateStringRenderer;
import com.github.izerui.devops.support.TypeEnum;
import com.google.cloud.tools.jib.api.Containerizer;
import com.google.cloud.tools.jib.api.Jib;
import com.google.cloud.tools.jib.api.LogEvent;
import com.google.cloud.tools.jib.api.RegistryImage;
import com.google.cloud.tools.jib.api.buildplan.AbsoluteUnixPath;
import lombok.extern.slf4j.Slf4j;

import java.io.File;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.Instant;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Slf4j
public class HtmlHandler extends AbstraceHandler implements Constants {

    @Override
    public boolean process(RequestContext request, HandlerChain chain) throws Exception {
        TemplateStringRenderer stringRenderer = request.getStringRenderer();
        File distTempDir = new File(request.getBuild().getTmpFolder(), "html");
        log.info(distTempDir.getPath());
        TAR.decompress(request.getBuild().getFile().getPath(), distTempDir);
        List<Path> paths = Arrays.asList(distTempDir.listFiles()).stream().map(File::toPath).collect(Collectors.toList());
        DevopsProperties.Registry registry = request.getProperties().getRegistry(request.getCluster().getName());
        Jib
                .from(
                        RegistryImage
                                .named(request.getDockerImageUrl(Optional.ofNullable(request.getBuild().getBaseImage()).orElse(HTML_BASE_IMAGE)))
                                .addCredential(registry.getUsername(), registry.getPassword())
                )
                .addLayer(paths, HTML_ROOT_PATH)
                .setWorkingDirectory(AbsoluteUnixPath.get("/"))
                .setCreationTime(Instant.now())
                .containerize(
                        Containerizer.to(
                                        RegistryImage.named(registry.getGroup() + "/" + request.getCluster().getSpace() + "/" + request.getApp().getName() + ":" + request.getBuild().getShortUuid())
                                                .addCredential(registry.getUsername(), registry.getPassword())
                                )
                                .setAllowInsecureRegistries(true)
                                .setAlwaysCacheBaseImage(true)
                                .setApplicationLayersCache(Paths.get(request.getProperties().getTmpdir() + "/tmp/cacheAbstractFuture"))
                                .setBaseImageLayersCache(Paths.get(request.getProperties().getTmpdir() + "/tmp/cacheAbstractFuture"))
                                .addEventHandler(LogEvent.class, logEvent -> chain.println(ColorOutput.CYAN(String.format("[%s] %s", logEvent.getLevel().name(), logEvent.getMessage()))))
                );
        chain.println(ColorOutput.GREEN("[success] 镜像上传成功!"));
        return true;
    }

    @Override
    public boolean isSupported(RequestContext request) {
        return request.getApp().getType().equals(TypeEnum.html);
    }
}
