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
 * 授权成功通知（create_auth）事件处理器（服务商模式）
 * <p>
 * 企业管理员扫码授权后推送，携带临时授权码 AuthCode：
 * 换取永久授权码（secret）→ 拉取企业授权信息 → upsert wx_corp_auth → 触发通讯录全量同步。
 */
@Slf4j
@Service
@AllArgsConstructor
@ConditionalOnSuiteMode
public class CreateAuthHandler implements WxEventHandler {

    private final IWxSuiteAuthService wxSuiteAuthService;

    @Override
    public void handle(Object payload) {
        if (!(payload instanceof SuiteWxCallbackPayload suitePayload)) {
            return;
        }
        WxCpTpXmlMessage msg = suitePayload.getXmlMessage();
        wxSuiteAuthService.handleCreateAuth(suitePayload.getApp(), msg.getAuthCode(),
                msg.getAuthCorpId(), msg.getState());
    }
}
