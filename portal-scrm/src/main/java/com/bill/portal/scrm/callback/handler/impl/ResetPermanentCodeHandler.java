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
 * 重置永久授权码通知（reset_permanent_code）事件处理器（服务商模式）
 * <p>
 * 服务商管理端代开发应用详情页点击「重新获取」secret 后推送，
 * 携带新的临时授权码 AuthCode，换取新的永久授权码（secret）并更新 wx_corp_auth。
 */
@Slf4j
@Service
@AllArgsConstructor
@ConditionalOnSuiteMode
public class ResetPermanentCodeHandler implements WxEventHandler {

    private final IWxSuiteAuthService wxSuiteAuthService;

    @Override
    public void handle(Object payload) {
        if (!(payload instanceof SuiteWxCallbackPayload suitePayload)) {
            return;
        }
        WxCpTpXmlMessage msg = suitePayload.getXmlMessage();
        wxSuiteAuthService.handleResetPermanentCode(suitePayload.getApp(),
                msg.getAuthCorpId(), msg.getAuthCode());
    }
}
