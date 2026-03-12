package com.github.izerui.devops.support;

import com.github.izerui.devops.DevopsException;
import com.github.izerui.devops.context.DevopsProperties;
import com.github.izerui.devops.context.RequestContext;
import com.github.izerui.devops.handler.HandlerChain;
import com.google.common.collect.Lists;
import com.google.common.io.CharSink;
import com.google.common.io.FileWriteMode;
import com.google.common.io.Files;
import me.chanjar.weixin.cp.bean.message.WxCpXmlMessage;
import me.chanjar.weixin.cp.util.json.WxCpGsonBuilder;
import org.joda.time.DateTime;

import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.List;

/**
 * @author liuyuhua
 * @date 2022/4/11
 */
public final class AuthorizeFileUtils {

    private final static String PERMISSION_FILE_NAME = "permission.auth";


    public static void refusePermission(DevopsProperties properties) {
        File permissionFile = new File(properties.getTmpdir() + "/" + PERMISSION_FILE_NAME);
        permissionFile.delete();
    }

    public static void writePermission(WxCpXmlMessage wxCpXmlMessage, DevopsProperties properties) {
        try {
            File permissionFile = new File(properties.getTmpdir() + "/" + PERMISSION_FILE_NAME);
            if (permissionFile.exists() && permissionFile.length() > 5 * 1024 * 1024) { //5M
                Files.write(wxCpXmlMessage.toString().getBytes(StandardCharsets.UTF_8), permissionFile);
            } else {
                CharSink charSink = Files.asCharSink(permissionFile, StandardCharsets.UTF_8, FileWriteMode.APPEND);
                charSink.writeLines(Lists.newArrayList(wxCpXmlMessage.toString()));
            }
        } catch (Exception ex) {
            if (ex instanceof DevopsException) {
                throw (DevopsException) ex;
            }
            throw new DevopsException(ex.getMessage(), ex);
        }
    }

    public static void checkPermission(RequestContext request, HandlerChain chain) {
        if (!request.needCheckPermission()) {
            return;
        }
        WxCpXmlMessage wxCpXmlMessage = getLastPermission(request.getProperties());
        if (wxCpXmlMessage.getCreateTime() == null) {
            throw new DevopsException("授权文件不存在，发布终止。");
        }
        DateTime expirationDateTime = getExpirationDateTime(wxCpXmlMessage, request.getProperties());
        if (expirationDateTime.isBeforeNow()) {
            throw new DevopsException(wxCpXmlMessage.getFromUserName() + "的授权已于：" + expirationDateTime.toString("yyyy-MM-dd HH:mm:ss") + "过期。");
        }
        chain.println("授权人: " + wxCpXmlMessage.getFromUserName() + " 预计过期时间: " + expirationDateTime.toString("yyyy-MM-dd HH:mm:ss"));
    }

    public static WxCpXmlMessage getLastPermission(DevopsProperties properties) {
        WxCpXmlMessage wxCpXmlMessage;
        try {
            File permissionFile = new File(properties.getTmpdir() + "/" + PERMISSION_FILE_NAME);
            if (!permissionFile.exists()) {
                wxCpXmlMessage = new WxCpXmlMessage();
            } else {
                List<String> lines = Files.readLines(permissionFile, StandardCharsets.UTF_8);
                String json = lines.get(lines.size() - 1);
                wxCpXmlMessage = WxCpGsonBuilder.create().fromJson(json, WxCpXmlMessage.class);
            }
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
        return wxCpXmlMessage;
    }

    public static DateTime getExpirationDateTime(WxCpXmlMessage wxCpXmlMessage, DevopsProperties properties) {
        Long createTime = wxCpXmlMessage.getCreateTime();
        if (createTime == null) {
            return null;
        }
        Integer minutes = properties.getPermission().getMinutes(wxCpXmlMessage.getEventKey());
        DateTime expirationDateTime = new DateTime(createTime * 1000).plusMinutes(minutes);
        return expirationDateTime;
    }
}
