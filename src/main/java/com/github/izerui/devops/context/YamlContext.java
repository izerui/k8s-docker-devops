package com.github.izerui.devops.context;

import com.github.izerui.devops.support.KindEnum;
import lombok.Data;

@Data
public class YamlContext {
    private KindEnum kind;
    private String templateContent;
    private String renderContent;
}
