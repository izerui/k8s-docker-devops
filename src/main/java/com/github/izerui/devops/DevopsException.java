package com.github.izerui.devops;

/**
 * @author liuyuhua
 * @date 2022/3/29
 */
public class DevopsException extends RuntimeException{

    public DevopsException() {
    }

    public DevopsException(String message) {
        super(message);
    }

    public DevopsException(String message, Throwable cause) {
        super(message, cause);
    }
}
