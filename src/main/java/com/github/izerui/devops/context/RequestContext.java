package com.github.izerui.devops.context;

import com.github.izerui.devops.support.RepositoryManager;
import com.github.izerui.devops.support.TemplateStringRenderer;
import com.github.izerui.devops.support.TypeEnum;
import com.github.izerui.devops.support.impl.GitRepositoryManager;
import com.github.izerui.devops.support.impl.HandlebarsStringRenderer;
import com.google.common.collect.Maps;
import lombok.Builder;
import lombok.Getter;
import lombok.ToString;
import org.apache.commons.io.FileUtils;
import org.apache.commons.lang3.StringUtils;
import org.joda.time.DateTime;
import org.springframework.web.multipart.MultipartFile;

import java.io.Closeable;
import java.io.File;
import java.io.IOException;
import java.io.Serializable;
import java.nio.ByteBuffer;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.nio.file.attribute.PosixFilePermissions;
import java.util.EnumSet;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

import static java.nio.file.attribute.PosixFilePermission.*;

@Getter
@ToString
public final class RequestContext implements Serializable, Closeable {
    private DevopsProperties properties;
    private AppContext app;
    private ClusterContext cluster;
    private BuildContext build;
    private transient RepositoryManager repositoryManager;
    private transient TemplateStringRenderer stringRenderer;

    /**
     * 请求上下文对象
     *
     * @param properties    配置信息
     * @param params        请求参数
     * @param multipartFile 上传的文件
     * @throws IOException
     */
    public RequestContext(DevopsProperties properties, Map<String, String> params, MultipartFile multipartFile) throws IOException {
        params = Maps.filterEntries(params, entry -> StringUtils.isNotBlank(entry.getValue()) && !"null".equals(entry.getValue()));
        this.stringRenderer = new HandlebarsStringRenderer();
        this.initProperties(properties);
        this.initCluster(params);
        this.initApp(params);
        this.initBuild(params, multipartFile);
        this.initRepositoryManager();
    }

    private void initProperties(DevopsProperties properties) {
        this.properties = properties;
    }

    private void initBuild(Map<String, String> params, MultipartFile multipartFile) throws IOException {
        File tmpFolder = Files.createTempDirectory(Paths.get(properties.getTmpdir()), "tmp_", PosixFilePermissions.asFileAttribute(EnumSet
                .of(OWNER_READ, OWNER_WRITE, OWNER_EXECUTE))).toFile();
        File file = new File(tmpFolder, this.app.name + this.app.getType().getFileSuffix());
        if (multipartFile != null) {
            multipartFile.transferTo(file);
        }
        BuildContext.Builder builder = BuildContext.builder()
                .arguments(params.get("arguments"))
                .baseImage(params.get("image"))
                .tmpFolder(tmpFolder)
                .file(file)
                .user(params.get("user") != null ? params.get("user") : "未知用户")
                .branch(params.get("branch"));
        if (params.get("shortUuid") != null) {
            builder.shortUuid(params.get("shortUuid"));
        } else {
            builder.shortUuid(Long.toString(ByteBuffer.wrap(UUID.randomUUID().toString().getBytes()).getLong(), Character.MAX_RADIX));
        }
        this.build = builder.build();
    }

    private void initApp(Map<String, String> params) {
        this.app = AppContext.builder()
                .name(params.get("app"))
                .version(params.get("version"))
                .profile(params.get("profile"))
                .port(params.get("port") == null ? 0 : Integer.valueOf(params.get("port")))
                .type(TypeEnum.valueOf(params.get("type")))
                .replicas(Integer.valueOf(Optional.ofNullable(params.get("replicas")).orElse("1")))
                .bootVersion(params.get("boot-version") != null ? params.get("boot-version") : "2.3.12")
                .build();
    }

    private void initCluster(Map<String, String> params) {
        String clusterSpace = Optional.ofNullable(params.get("space")).orElse(params.get("profile"));
        String clusterName = Optional.ofNullable(params.get("cluster")).orElse(clusterSpace != null && clusterSpace.contains("yunji") ? "aws" : "local");
        // 兼容老的前端,不传递cluster的情况
        if (clusterSpace.equals("volc")) {
            clusterSpace = "yunji";
            clusterName = "volc";
        }
        this.cluster = ClusterContext.builder()
                .name(clusterName)
                .space(clusterSpace)
                .build();
    }

    private void initRepositoryManager() {
        this.repositoryManager = new GitRepositoryManager(this.properties, this.stringRenderer);
    }


    public boolean needCheckPermission() {
        if (properties.getPermission() != null && properties.getPermission().getAuthorizeClusterNames() != null && properties.getPermission().getAuthorizeClusterNames().contains(cluster.name)) {
            return true;
        }
        return false;
    }

    @Override
    public void close() throws IOException {
        if (this.build.file != null && this.build.file.exists()) {
            this.build.file.delete();
        }
        if (this.build.tmpFolder != null && this.build.tmpFolder.exists()) {
            FileUtils.deleteDirectory(this.build.tmpFolder);
        }
    }

    @Builder(builderClassName = "Builder")
    @Getter
    public static class AppContext {
        private String name;
        private String version;
        private String profile;
        private Integer port;
        private TypeEnum type;
        private Integer replicas;
        private String bootVersion;
    }

    @Builder(builderClassName = "Builder")
    @Getter
    public static class ClusterContext {
        private String name;
        private String space;
    }

    @Builder(builderClassName = "Builder")
    @Getter
    public static class BuildContext {
        private String user;
        private String branch;
        private File tmpFolder;
        private File file;
        private String baseImage;
        private String arguments;
        private String shortUuid;
        private final String time = DateTime.now().toString("yyyy-MM-dd HH:mm:ss");

        public String getArguments() {
            return Optional.ofNullable(arguments).orElse("");
        }

    }


    public String getDockerImageUrl(String appPath) {
        return properties.getRegistry(cluster.getName()).getGroup() + "/" + appPath;
    }

}
