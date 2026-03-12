package com.github.izerui.devops.message;

import com.github.izerui.devops.context.DevopsProperties;
import com.github.izerui.devops.support.AuthorizeFileUtils;
import com.github.izerui.weixin.CpService;
import com.github.izerui.weixin.provider.CpListener;
import lombok.extern.slf4j.Slf4j;
import me.chanjar.weixin.cp.bean.message.WxCpMessage;
import me.chanjar.weixin.cp.bean.message.WxCpXmlMessage;
import org.joda.time.DateTime;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Slf4j
@Component
public class WxCpListener implements CpListener {

    @Autowired
    private DevopsProperties properties;
    @Autowired
    private CpService cpService;


    @Override
    public void listener(String tenantId, WxCpXmlMessage wxMessage, CpService wxCpService) {
        try {
            if (properties.getPermission().isPermissionEvent(wxMessage.getEventKey()) && properties.getPermission().getUserNames().contains(wxMessage.getFromUserName())) {
                log.info("{} 开始授权 事件: {} 消息: {} 时间:{}", wxMessage.getFromUserName(), wxMessage.getEventKey(), wxMessage.toString(), DateTime.now().toString("yyyy-MM-dd HH:mm:ss"));
                AuthorizeFileUtils.writePermission(wxMessage, properties);
                WxCpMessage reply = WxCpMessage.MARKDOWN()
                        .toUser("@all")
                        .content("## CI/CD授权成功\n" +
                                ">* 授权人 ：<font color=\"comment\">" + wxMessage.getFromUserName() + "</font>\n" +
                                ">* 过期时间：<font color=\"warning\">" + AuthorizeFileUtils.getExpirationDateTime(wxMessage, properties).toString("yyyy-MM-dd HH:mm:ss") + "</font>")
                        .build();
                cpService.getMessageService().send(reply);
            } else if (properties.getPermission().isRefuseEvent(wxMessage.getEventKey()) && properties.getPermission().getUserNames().contains(wxMessage.getFromUserName())) {
                log.info("{} 移除授权 事件: {} 消息: {} 时间:{}", wxMessage.getFromUserName(), wxMessage.getEventKey(), wxMessage.toString(), DateTime.now().toString("yyyy-MM-dd HH:mm:ss"));
                AuthorizeFileUtils.refusePermission(properties);
                WxCpMessage reply = WxCpMessage.MARKDOWN()
                        .toUser("@all")
                        .content("## 移除授权成功\n" +
                                ">* 操作人 ：<font color=\"comment\">" + wxMessage.getFromUserName() + "</font>")
                        .build();
                cpService.getMessageService().send(reply);
            } else if (properties.getPermission().isQueryEvent(wxMessage.getEventKey())) {
                log.info("{} 查询授权 事件: {} 消息: {} 时间:{}", wxMessage.getFromUserName(), wxMessage.getEventKey(), wxMessage.toString(), DateTime.now().toString("yyyy-MM-dd HH:mm:ss"));
                WxCpXmlMessage lastPermission = AuthorizeFileUtils.getLastPermission(properties);
                DateTime expirationDateTime = AuthorizeFileUtils.getExpirationDateTime(lastPermission, properties);
                if (expirationDateTime == null) {
                    WxCpMessage reply = WxCpMessage.MARKDOWN()
                            .toUser(wxMessage.getFromUserName())
                            .content("## 查询授权状态\n" +
                                    ">* 状态 ：<font color=\"info\">已过期</font>\n" +
                                    ">* 过期时间：<font color=\"warning\">授权不存在</font>")
                            .build();
                    cpService.getMessageService().send(reply);
                } else {
                    WxCpMessage reply = WxCpMessage.MARKDOWN()
                            .toUser(wxMessage.getFromUserName())
                            .content("## 查询授权状态\n" +
                                    ">* 状态 ：<font color=\"info\">" + (expirationDateTime.isBeforeNow() ? "已过期" : "未过期") + "</font>\n" +
                                    ">* 最后授权人 ：<font color=\"comment\">" + lastPermission.getFromUserName() + "</font>\n" +
                                    ">* 过期时间：<font color=\"warning\">" + AuthorizeFileUtils.getExpirationDateTime(lastPermission, properties).toString("yyyy-MM-dd HH:mm:ss") + "</font>")
                            .build();
                    cpService.getMessageService().send(reply);
                }
            } else {
                log.info("{} 不支持当前操作 事件: {} 消息: {} 时间:{}", wxMessage.getFromUserName(), wxMessage.getEventKey(), wxMessage.toString(), DateTime.now().toString("yyyy-MM-dd HH:mm:ss"));
                WxCpMessage reply = WxCpMessage.MARKDOWN()
                        .toUser(wxMessage.getFromUserName())
                        .content("## 您没有权限操作!\n" +
                                ">* 操作人 ：<font color=\"comment\">" + wxMessage.getFromUserName() + "</font>")
                        .build();
                cpService.getMessageService().send(reply);
            }
        } catch (Exception ex) {
            throw new RuntimeException(ex.getMessage(), ex);
        }
    }
}
