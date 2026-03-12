package com.github.izerui.devops.handler;

import com.github.izerui.devops.context.RequestContext;
import com.github.izerui.devops.support.AuthorizeFileUtils;

/**
 * @author liuyuhua
 * @date 2022/4/11
 */
public class PermissionCheckHandler extends AbstraceHandler {

    @Override
    public boolean process(RequestContext request, HandlerChain chain) throws Exception {
        AuthorizeFileUtils.checkPermission(request, chain);
        return true;
    }
}
