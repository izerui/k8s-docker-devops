package com.github.izerui.devops.support.impl;

import com.github.izerui.devops.DevopsException;
import com.github.izerui.devops.support.TemplateStringRenderer;
import com.github.jknack.handlebars.Context;
import com.github.jknack.handlebars.Handlebars;
import com.github.jknack.handlebars.Helper;
import com.github.jknack.handlebars.Template;
import com.github.jknack.handlebars.helper.ConditionalHelpers;
import com.github.jknack.handlebars.helper.StringHelpers;
import org.apache.commons.codec.binary.Base64;

import java.nio.charset.StandardCharsets;

/**
 * @author liuyuhua
 * @date 2022/3/31
 */
public class HandlebarsStringRenderer implements TemplateStringRenderer {

    private final static Handlebars HANDLEBARS;

    static {
        HANDLEBARS = new Handlebars();
        HANDLEBARS.registerHelper("base64", (Helper<String>) (context, options) -> Base64.encodeBase64String(context.getBytes(StandardCharsets.UTF_8)));
        HANDLEBARS.registerHelpers(ConditionalHelpers.class);
        HANDLEBARS.registerHelpers(StringHelpers.class);
    }

    @Override
    public String render(String input, Object model) {
        try {
            if (input == null) {
                return null;
            }
            Template template = HANDLEBARS.compileInline(input);
            String content = template.apply(Context.newContext(model));
            return content;
        } catch (Exception ex) {
            throw new DevopsException("模板渲染失败:" + ex.getMessage());
        }
    }

}
