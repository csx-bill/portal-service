package com.bill.portal.scrm.callback.handler.impl;

import com.bill.portal.scrm.callback.dto.SuiteWxCallbackPayload;
import com.bill.portal.scrm.callback.handler.WxEventHandler;
import com.bill.portal.scrm.core.annotation.ConditionalOnSuiteMode;
import com.bill.portal.scrm.corp.service.IWxSuiteAuthService;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

/**
 * 推送 suite_ticket 事件处理器（服务商模式）
 * <p>
 * 企微每 10 分钟向模板回调 URL 推送一次 suite_ticket，
 * 保存到 TP 配置存储（Redis）后模板凭证 suite_access_token 才能正常获取/刷新。
 */
@Slf4j
@Service
@AllArgsConstructor
@ConditionalOnSuiteMode
public class SuiteTicketHandler implements WxEventHandler {

    private final IWxSuiteAuthService wxSuiteAuthService;

    @Override
    public void handle(Object payload) {
        if (!(payload instanceof SuiteWxCallbackPayload suitePayload)) {
            return;
        }
        String app = suitePayload.getApp();
        String suiteTicket = suitePayload.getXmlMessage().getSuiteTicket();
        wxSuiteAuthService.saveSuiteTicket(app, suiteTicket);
    }
}
