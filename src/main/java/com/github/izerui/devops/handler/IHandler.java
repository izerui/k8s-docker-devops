package com.github.izerui.devops.handler;

import com.github.izerui.devops.context.RequestContext;

public interface IHandler {

    /**
     * 链式调用入口
     *
     * @param request
     * @param chain
     * @throws Exception
     */
    void doProcess(RequestContext request, HandlerChain chain) throws Exception;

    /**
     * 实际执行
     * @param request
     * @param chain
     * @return true: 继续执行 false: 跳出当前链
     * @throws Exception
     */
    boolean process(RequestContext request, HandlerChain chain) throws Exception;

    /**
     * 是否跳过异常，继续执行
     *
     * @return
     */
    default boolean skipException() {
        return false;
    }

    /**
     * 是否执行当前process
     *
     * @param request
     * @return
     */
    default boolean isSupported(RequestContext request) {
        return true;
    }
}
