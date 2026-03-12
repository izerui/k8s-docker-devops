package wxcp;

import com.github.izerui.devops.Application;
import com.google.common.collect.Lists;
import me.chanjar.weixin.common.error.WxErrorException;
import me.chanjar.weixin.cp.api.WxCpService;
import me.chanjar.weixin.cp.bean.oa.SummaryInfo;
import me.chanjar.weixin.cp.bean.oa.WxCpOaApplyEventRequest;
import me.chanjar.weixin.cp.bean.oa.WxCpTemplateResult;
import me.chanjar.weixin.cp.bean.oa.applydata.ApplyDataContent;
import me.chanjar.weixin.cp.bean.oa.applydata.ContentValue;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.junit4.SpringRunner;

import java.util.Arrays;
import java.util.Collections;

/**
 * @author liuyuhua
 * @date 2022/4/11
 */
@SpringBootTest(classes = Application.class)
public class WxcpTests {

    @Autowired
    private WxCpService wxCpService;


    @Test
    public void testUser() throws WxErrorException {
        String userId = wxCpService.getUserService().getUserId("13911523134");
        System.out.println(userId);
    }

    @Test
    public void getTemplate() throws WxErrorException {
        WxCpTemplateResult templateDetail = wxCpService.getOaService().getTemplateDetail("C4NyrRn45BWUwEQ1jyXTKJxWbvgVCi27fDGsYfPrZ");
        System.out.println(templateDetail.toString());
    }

    @Test
    public void submitAudit() throws WxErrorException {
        WxCpOaApplyEventRequest request = new WxCpOaApplyEventRequest();
        request.setCreatorUserId("serv");
        request.setTemplateId("C4NyrRn45BWUwEQ1jyXTKJxWbvgVCi27fDGsYfPrZ");
        request.setUseTemplateApprover(0);
        request.setApprovers(Lists.newArrayList(new WxCpOaApplyEventRequest.Approver().setAttr(1).setUserIds(new String[]{"serv"})));
        request.setApplyData(
                new WxCpOaApplyEventRequest.ApplyData()
                        .setContents(Collections.singletonList(new ApplyDataContent()
                                .setControl("Text").setId("Text-15111111111").setValue(new ContentValue().setText("文本填写的内容"))))
        );
        request.setSummaryList(
                Arrays.asList(new SummaryInfo()
                                .setSummaryInfoData(Collections.singletonList(new SummaryInfo.SummaryInfoData().setLang("zh_CN").setText("摘要第1行"))),
                        new SummaryInfo()
                                .setSummaryInfoData(Collections.singletonList(new SummaryInfo.SummaryInfoData().setLang("zh_CN").setText("摘要第2行"))),
                        new SummaryInfo()
                                .setSummaryInfoData(Collections.singletonList(new SummaryInfo.SummaryInfoData().setLang("zh_CN").setText("摘要第3行"))))
        );
        String apply = wxCpService.getOaService().apply(request);
        System.out.println("表单：" + apply + " 启动成功");
    }


}
