package com.github.izerui.devops.support;

import org.springframework.beans.BeansException;
import org.springframework.context.ApplicationContext;
import org.springframework.context.ApplicationContextAware;

/**
 * @author liuyuhua
 * @date 2022/4/20
 */
public final class SpringContextHolder implements ApplicationContextAware {

    private static ApplicationContext APPLICATION_CONTEXT;

    @Override
    public void setApplicationContext(ApplicationContext applicationContext) throws BeansException {
        SpringContextHolder.APPLICATION_CONTEXT = applicationContext;
    }

    public static <T> T getBean(Class<T> requiredType) throws BeansException {
        return SpringContextHolder.APPLICATION_CONTEXT.getBean(requiredType);
    }
}
