package com.github.izerui.devops.support;

import com.github.izerui.devops.context.DevopsProperties;

/**
 * 用来重写Registry的用户密码
 * 例如： aws 需要通过appId和appSecret获取到token，将username重写成'AWS'， password重写成[token]
 * @author liuyuhua
 * @date 2022/4/7
 */
public interface RegistryPasswordRewriter {

    /**
     * 重写密码
     * @param registry
     */
    void rewrite(DevopsProperties.Registry registry);
}
