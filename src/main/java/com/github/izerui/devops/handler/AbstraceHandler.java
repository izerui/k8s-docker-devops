package com.github.izerui.devops.handler;

import com.github.izerui.devops.context.RequestContext;
import lombok.extern.slf4j.Slf4j;

/**
 * @author liuyuhua
 * @date 2022/4/20
 */
@Slf4j
public abstract class AbstraceHandler implements IHandler {

    @Override
    public void doProcess(RequestContext request, HandlerChain chain) throws Exception {
        long startTime = System.currentTimeMillis();
        boolean process = this.process(request, chain);
        log.info("{} 耗时(ms): {}", this.getClass().getName(), System.currentTimeMillis() - startTime);
        if (process) {
            chain.doProcess(request);
        }
    }

}
