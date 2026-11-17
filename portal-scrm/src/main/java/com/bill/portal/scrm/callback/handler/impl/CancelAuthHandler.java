package com.bill.portal.scrm.callback.handler.impl;

import com.bill.portal.scrm.callback.dto.SuiteWxCallbackPayload;
import com.bill.portal.scrm.callback.handler.WxEventHandler;
import com.bill.portal.scrm.core.annotation.ConditionalOnSuiteMode;
import com.bill.portal.scrm.corp.service.IWxSuiteAuthService;
import me.chanjar.weixin.cp.bean.message.WxCpTpXmlMessage;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

/**
 * 取消授权通知（cancel_auth）事件处理器（服务商模式）
 * <p>
 * 企业在企微管理后台取消授权后推送，标记 wx_corp_auth.auth_status=0，保留记录。
 */
@Slf4j
@Service
@AllArgsConstructor
@ConditionalOnSuiteMode
public class CancelAuthHandler implements WxEventHandler {

    private final IWxSuiteAuthService wxSuiteAuthService;

    @Override
    public void handle(Object payload) {
        if (!(payload instanceof SuiteWxCallbackPayload suitePayload)) {
            return;
        }
        WxCpTpXmlMessage msg = suitePayload.getXmlMessage();
        wxSuiteAuthService.handleCancelAuth(suitePayload.getApp(), msg.getAuthCorpId());
    }
}
