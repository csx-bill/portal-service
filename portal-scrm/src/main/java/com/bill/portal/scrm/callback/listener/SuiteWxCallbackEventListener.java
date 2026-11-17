package com.bill.portal.scrm.callback.listener;

import com.bill.portal.scrm.callback.dto.SuiteWxCallbackPayload;
import com.bill.portal.scrm.callback.handler.SuiteLifecycleEventDispatcher;
import com.bill.portal.scrm.callback.handler.WxEventDispatcher;
import com.bill.portal.scrm.common.enums.EventType;
import com.bill.portal.scrm.core.annotation.ConditionalOnSuiteMode;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import me.chanjar.weixin.cp.bean.message.WxCpTpXmlMessage;
import org.springframework.context.event.EventListener;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@AllArgsConstructor
@ConditionalOnSuiteMode
public class SuiteWxCallbackEventListener {

    private final SuiteLifecycleEventDispatcher suiteLifecycleDispatcher;

    private final WxEventDispatcher dispatcher;

    @Async
    @EventListener
    public void onSuiteCallbackEvent(SuiteWxCallbackPayload payload) {

        String app = payload.getApp();
        WxCpTpXmlMessage xmlMessage = payload.getXmlMessage();

        // 1. 服务商授权生命周期推送（suite_ticket/授权通知/重置永久授权码）：MsgType、Event 为空，仅 InfoType 有值
        if (EventType.isSuiteInfoType(xmlMessage.getInfoType())) {
            suiteLifecycleDispatcher.dispatch(EventType.of(xmlMessage.getInfoType()), payload);
            return;
        }

        // 2. 企业业务事件（通讯录/客户/群/标签变更）：按 Event 白名单过滤
        if (!EventType.isHandleEvent(xmlMessage.getEvent())) {
            log.info("【服务商应用】忽略不处理的事件类型: app={}, infoType={}, eventType={}",
                    app, xmlMessage.getInfoType(), xmlMessage.getEvent());
            return;
        }

        dispatcher.dispatch(xmlMessage.getEvent(),payload);

    }
}
