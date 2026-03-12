package com.github.izerui.devops.support;

public enum TypeEnum {
    jar(".jar"), html(".tar.gz"), python("");

    private String fileSuffix;

    TypeEnum(String fileSuffix) {
        this.fileSuffix = fileSuffix;
    }

    public String getFileSuffix() {
        return fileSuffix;
    }
}
