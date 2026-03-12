package com.github.izerui.devops.support;

import com.github.izerui.devops.context.RequestContext;
import com.github.izerui.devops.context.YamlContext;

import java.util.List;

/**
 * 存储k8s配置及yaml模板的仓库
 *
 * @author liuyuhua
 */
public interface RepositoryManager {

    /**
     * 获取k8s ca证书内容
     *
     * @param request
     * @return
     */
    String getK8sCacertData(RequestContext request);

    /**
     * 获取k8s的认证token
     *
     * @param request
     * @return
     */
    String getK8sOauthToken(RequestContext request);

    /**
     * 获取k8s配置文件内容
     */
    String getK8sConfigContent(RequestContext request);

    /**
     * 获取对应的应用的相关yaml文件内容
     *
     * @param request
     * @return
     */
    List<YamlContext> getYamlContexts(RequestContext request);

}
