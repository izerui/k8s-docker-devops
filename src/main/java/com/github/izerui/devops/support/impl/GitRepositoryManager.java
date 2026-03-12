package com.github.izerui.devops.support.impl;

import com.github.izerui.devops.DevopsException;
import com.github.izerui.devops.context.DevopsProperties;
import com.github.izerui.devops.context.RequestContext;
import com.github.izerui.devops.context.YamlContext;
import com.github.izerui.devops.support.KindEnum;
import com.github.izerui.devops.support.RepositoryManager;
import com.github.izerui.devops.support.TemplateStringRenderer;
import lombok.Getter;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.io.FileUtils;
import org.apache.commons.lang3.StringUtils;
import org.eclipse.jgit.api.Git;
import org.eclipse.jgit.api.errors.GitAPIException;
import org.eclipse.jgit.lib.BranchConfig;
import org.eclipse.jgit.transport.UsernamePasswordCredentialsProvider;
import org.springframework.util.FileCopyUtils;

import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.*;
import java.util.stream.Collectors;

/**
 * @author liuyuhua
 */
@Slf4j
public class GitRepositoryManager implements RepositoryManager {

    private final Git git;
    @Getter
    private final DevopsProperties properties;
    private TemplateStringRenderer stringRenderer;

    /**
     * 集群的ca证书路径
     */
    private final static String CLUSTER_CA_FILE_PATH = "/cluster/{{cluster.name}}/config/ca.crt";
    /**
     * 集群的token文件路径
     */
    private final static String CLUSTER_TOKEN_FILE_PATH = "/cluster/{{cluster.name}}/config/token.json";
    /**
     * 集群的kube配置文件路径
     */
    private final static String CLUSTER_CONFIG_FILE_PATH = "/cluster/{{cluster.name}}/config/config";
    /**
     * 应用所属的yaml模板文件所在文件夹路径
     */
    private final static String TEMPLATES_FOLDER_PATH = "/cluster/{{cluster.name}}/templates/{{cluster.space}}/{{app.type}}/";
    /**
     * 应用的yaml配置文件所在文件夹路径
     */
    private final static String APPLICATION_FOLDER_PATH = TEMPLATES_FOLDER_PATH + "/{{app.name}}/";

    public GitRepositoryManager(DevopsProperties properties, TemplateStringRenderer stringRenderer) {
        this.properties = properties;
        this.stringRenderer = stringRenderer;
        try {
            File directory = new File(properties.getGit().getPath());
            if (!directory.exists()) {
                log.info("begin git clone kubernetes project into {}", properties.getGit().getPath());
                this.git = Git.cloneRepository().setCredentialsProvider(getCredentialsProvider()).setURI(properties.getGit().getUrl()).setBranch(properties.getGit().getBranch()).setDirectory(directory).call();
                log.info("git clone {} into: {}", properties.getGit().getUrl(), git.getRepository().getDirectory().getParent());
            } else {
                this.git = Git.open(directory);
            }
            this.pull();
        } catch (Exception ex) {
            throw new DevopsException("初始化git仓库失败:" + ex.getMessage());
        }
    }

    private UsernamePasswordCredentialsProvider getCredentialsProvider() {
        return new UsernamePasswordCredentialsProvider(properties.getGit().getUsername(), properties.getGit().getPassword());
    }

    public void pull() throws GitAPIException, IOException {
        String branch = properties.getGit().getBranch();
        if (git.getRepository().getBranch() == null
                || !git.getRepository().getBranch().equals(branch)) {
            if (git.getRepository().findRef(branch) != null) {
                git.branchDelete().setBranchNames(branch).call();
            }
            git.checkout().setCreateBranch(true).setName(branch).setForceRefUpdate(true).call();
        }
        git.pull()
                .setRebase(BranchConfig.BranchRebaseMode.REBASE)
                .setCredentialsProvider(getCredentialsProvider()).call();
    }

    private File getGitRootPath() {
        return git.getRepository().getDirectory().getParentFile();
    }

    /**
     * 从仓库相对路径中读取文件内容
     *
     * @param filePath
     * @return
     * @throws IOException
     */
    private String readFileString(String filePath) {
        try {
            File directory = this.getGitRootPath();
            File file = new File(directory, filePath);
            if (file.exists()) {
                return new String(FileCopyUtils.copyToByteArray(file), StandardCharsets.UTF_8);
            }
        } catch (IOException e) {
            ;
        }
        return null;
    }

    /**
     * 将内容写入到仓库的相对路径文件中
     *
     * @param filePath
     * @param content
     * @return
     * @throws IOException
     */
    private File writeFileString(String filePath, String content) {
        try {
            File directory = this.getGitRootPath();
            File distFile = new File(directory, filePath);
            FileUtils.writeStringToFile(distFile, content, StandardCharsets.UTF_8);
            return distFile;
        } catch (IOException e) {
            throw new DevopsException("写入dist目标yaml文件出错:" + e.getMessage());
        }
    }


    /**
     * 获取k8s证书
     */
    @Override
    public String getK8sCacertData(RequestContext request) {
        return readFileString(request.getStringRenderer().render(CLUSTER_CA_FILE_PATH, request));
    }

    /**
     * 获取token
     */
    @Override
    public String getK8sOauthToken(RequestContext request) {
        return readFileString(request.getStringRenderer().render(CLUSTER_TOKEN_FILE_PATH, request));
    }

    /**
     * 获取k8s配置文件
     */
    @Override
    public String getK8sConfigContent(RequestContext request) {
        return readFileString(request.getStringRenderer().render(CLUSTER_CONFIG_FILE_PATH, request));
    }

    /**
     * 获取k8s配置文件
     */
    public String getK8sConfigContent(String clusterName) {
        Map map = new HashMap();
        map.put("cluster", new HashMap<>() {{
            put("name", clusterName);
        }});
        return readFileString(stringRenderer.render(CLUSTER_CONFIG_FILE_PATH, map));
    }


    /**
     * 获取对应的应用的相关yaml文件内容
     *
     * @return
     */
    @Override
    public List<YamlContext> getYamlContexts(RequestContext request) {
        String[] repositoryFilePaths = {
                request.getStringRenderer().render(APPLICATION_FOLDER_PATH, request),
                request.getStringRenderer().render(TEMPLATES_FOLDER_PATH, request)
        };
        return Arrays.asList(KindEnum.values()).stream().map(kindEnum -> {
            YamlContext yamlContext = new YamlContext();
            yamlContext.setKind(kindEnum);
            String templateContent = Optional.ofNullable(readFileString(repositoryFilePaths[0] + kindEnum.name() + ".yaml")).orElse(readFileString(repositoryFilePaths[1] + kindEnum.name() + ".yaml"));
            // 如果获取的模板内容为空，表示当前kind类型不需要apply
            if (StringUtils.isEmpty(templateContent)) {
                return null;
            }
            String renderContent = stringRenderer.render(templateContent, request);
            yamlContext.setTemplateContent(templateContent);
            yamlContext.setRenderContent(renderContent);
            return yamlContext;
        }).filter(Objects::nonNull).collect(Collectors.toList());
    }


}
