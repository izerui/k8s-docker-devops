package com.github.izerui.devops;

import com.github.izerui.devops.context.DevopsProperties;
import com.github.izerui.devops.support.SpringContextHolder;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableConfigurationProperties(DevopsProperties.class)
@EnableAsync
@EnableScheduling
public class Application {

    @Bean
    public SpringContextHolder contextHolder() {
        return new SpringContextHolder();
    }

    @Bean
    public CommandLineRunner commandLineRunner(DevopsProperties properties) {
        return args -> {
            System.setProperty("java.io.tmpdir", properties.getTmpdir());
            // 设置解析成功的域名记录JVM中缓存的有效时间，JVM默认是永远有效，这样一来域名IP重定向必须重启JVM，这里修改为5秒钟有效，0表示禁止缓存，-1表示永远有效
            java.security.Security.setProperty("networkaddress.cache.ttl", "5");
            // 设置解析失败的域名记录JVM中缓存的有效时间，JVM默认是10秒，0表示禁止缓存，-1表示永远有效
            java.security.Security.setProperty("networkaddress.cache.negative.ttl", "2");
        };
    }

    public static void main(String[] args) {
        SpringApplication.run(Application.class, args);
    }

}
