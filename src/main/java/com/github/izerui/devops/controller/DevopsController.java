package com.github.izerui.devops.controller;

import com.github.izerui.devops.context.DevopsProperties;
import com.github.izerui.devops.context.RequestContext;
import com.github.izerui.devops.handler.*;
import com.github.izerui.devops.support.ColorOutput;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import io.swagger.v3.oas.annotations.Operation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.Map;

@Slf4j
@RestController
public class DevopsController {

    @Autowired
    private DevopsProperties properties;

    private Gson gson = new GsonBuilder()
            .setPrettyPrinting()
            .disableHtmlEscaping()
            .create();

    @Operation(summary = "CI/CD")
    @PostMapping("/deploy")
    public String deploy(
            @RequestParam Map<String, String> params,
            @RequestParam(value = "file", required = false) MultipartFile file,
            HttpServletResponse response) {
        HandlerChain chain = new HandlerChain();
        try (RequestContext request = new RequestContext(properties, params, file)) {
            log.info(request.toString());
            if (file != null) {
                log.info("{} 大小: {}", file.getOriginalFilename(), file.getSize() / 1024 / 1000 + "/MB");
            }
            chain.println("请求变量：");
            chain.println(ColorOutput.BRIGHT_BLUE(gson.toJson(request)));
            chain.addHandler(new PermissionCheckHandler());
            chain.addHandler(new JarHandler());
            chain.addHandler(new HtmlHandler());
            chain.addHandler(new K8sHandler());
            chain.addHandler(new SuccessNotifyHandler());
            chain.doProcess(request);
            chain.println(ColorOutput.GREEN("发布成功： 应用: " + request.getApp().getName()));
        } catch (Exception e) {
            response.setStatus(500);
            chain.println(ColorOutput.BRIGHT_RED("Error: 应用发布碰到了一些问题，原因：" + e.getMessage()));
            chain.println(e);
            log.error(e.getMessage(), e);
        } finally {
            try {
                chain.close();
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
        return chain.getText();
    }


    @Operation(summary = "模板渲染测试")
    @PostMapping("/yaml")
    public String yaml(
            @RequestParam Map<String, String> params) {
        HandlerChain chain = new HandlerChain();
        try (RequestContext request = new RequestContext(properties, params, null)) {
            log.info(request.toString());
            chain.println("请求变量：");
            chain.println(ColorOutput.BRIGHT_BLUE(gson.toJson(request)));
            chain.addHandler(new K8sHandler(false));
            chain.doProcess(request);
        } catch (Exception e) {
            chain.println(ColorOutput.BRIGHT_RED("Error: 应用发布碰到了一些问题，原因：" + e.getMessage()));
            chain.println(e);
            log.error(e.getMessage(), e);
        } finally {
            try {
                chain.close();
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
        String text = chain.getText();
        text = text.replaceAll("\\e\\[[\\d;]*[^\\d;]", "");
        return text;
    }

}
