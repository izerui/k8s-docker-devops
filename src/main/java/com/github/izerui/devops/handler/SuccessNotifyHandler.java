package com.github.izerui.devops.handler;

import com.github.izerui.devops.context.RequestContext;
import com.github.izerui.devops.support.SpringContextHolder;
import com.github.izerui.weixin.CpService;
import lombok.extern.slf4j.Slf4j;
import me.chanjar.weixin.common.api.WxConsts;
import me.chanjar.weixin.cp.bean.message.WxCpMessage;
import me.chanjar.weixin.cp.bean.templatecard.HorizontalContent;
import me.chanjar.weixin.cp.bean.templatecard.TemplateCardJump;
import org.joda.time.DateTime;

import java.util.Arrays;
import java.util.List;
import java.util.Map;

/**
 * @author liuyuhua
 * @date 2022/4/20
 */
@Slf4j
public class SuccessNotifyHandler extends AbstraceHandler {

    @Override
    public boolean process(RequestContext request, HandlerChain chain) throws Exception {
        try {
            CpService cpService = SpringContextHolder.getBean(CpService.class);
            Map<String, String> clusterNotify = request.getProperties().getClusterNotify();
            if (clusterNotify != null && !clusterNotify.isEmpty()) {
                for (String clusterName : clusterNotify.keySet()) {
                    String wxTenantId = clusterNotify.get(clusterName);
                    if (request.getCluster().getName().equals(clusterName)) {
                        WxCpMessage reply = WxCpMessage.TEMPLATECARD().toUser("@all")
                                .cardType(WxConsts.TemplateCardType.TEXT_NOTICE)
                                .sourceIconUrl("http://www.yunji2025.com/_nuxt/img/logo.27aea34.png")
                                .sourceDesc("服务发布")
                                .mainTitleTitle(request.getApp().getName() + " (" + request.getCluster().getSpace() + ") 发布成功")
                                .mainTitleDesc("发布人: " + request.getBuild().getUser() + "  " + DateTime.now().toString("时间: yyyy-MM-dd HH:mm:ss"))
                                .horizontalContents(Arrays.asList(
                                        HorizontalContent.builder()
                                                .keyname("应用版本:")
                                                .value(request.getApp().getVersion())
                                                .build(),
                                        HorizontalContent.builder()
                                                .keyname("应用端口:")
                                                .value(String.valueOf(request.getApp().getPort()))
                                                .build(),
                                        HorizontalContent.builder()
                                                .keyname("负载数量:")
                                                .value(String.valueOf(request.getApp().getReplicas()))
                                                .build(),
                                        HorizontalContent.builder()
                                                .keyname("集群:")
                                                .value(request.getCluster().getName())
                                                .build(),
                                        HorizontalContent.builder()
                                                .keyname("环境:")
                                                .value(request.getCluster().getSpace())
                                                .build(),
                                        HorizontalContent.builder()
                                                .keyname("镜像版本:")
                                                .value(request.getBuild().getShortUuid())
                                                .build()))
                                .jumps(List.of(
                                        TemplateCardJump.builder()
                                                .type(1)
                                                .title("进入我的经管")
                                                .url("https://yj2025.com")
                                                .build()
                                ))
                                .cardActionType(1)
                                .cardActionUrl("https://yj2025.com")
                                .build();
                        cpService.tenant(wxTenantId, false).getMessageService().send(reply);
                    }
                }
            }
        } catch (Exception e) {
            log.error(e.getMessage(), e);
        }
        return true;
    }
}
