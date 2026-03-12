package com.github.izerui.devops.support;

/**
 * 模板渲染基础接口
 * @author liuyuhua
 * @date 2022/3/31
 */
public interface TemplateStringRenderer {

    /**
     * 模板渲染，接收input字符串，通过model参数进行模板渲染
     * @param input 模板内容
     * @param model 变量对象
     * @return 渲染后的字符内容
     */
    String render(String input, Object model);
}
