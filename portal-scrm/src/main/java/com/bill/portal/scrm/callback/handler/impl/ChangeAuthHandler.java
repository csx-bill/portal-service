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
 * 变更授权通知（change_auth）事件处理器（服务商模式）
 * <p>
 * 企业修改应用可见范围/应用资料变更等场景推送，刷新 wx_corp_auth 中的应用信息并恢复授权状态。
 */
@Slf4j
@Service
@AllArgsConstructor
@ConditionalOnSuiteMode
public class ChangeAuthHandler implements WxEventHandler {

    private final IWxSuiteAuthService wxSuiteAuthService;

    @Override
    public void handle(Object payload) {
        if (!(payload instanceof SuiteWxCallbackPayload suitePayload)) {
            return;
        }
        WxCpTpXmlMessage msg = suitePayload.getXmlMessage();
        wxSuiteAuthService.handleChangeAuth(suitePayload.getApp(), msg.getAuthCorpId());
    }
}
