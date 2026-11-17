package com.bill.portal.scrm.callback.handler;

import com.bill.portal.common.core.datascope.DataScopeBroker;
import com.bill.portal.scrm.callback.handler.impl.CancelAuthHandler;
import com.bill.portal.scrm.callback.handler.impl.ChangeAuthHandler;
import com.bill.portal.scrm.callback.handler.impl.CreateAuthHandler;
import com.bill.portal.scrm.callback.handler.impl.ResetPermanentCodeHandler;
import com.bill.portal.scrm.callback.handler.impl.SuiteTicketHandler;
import com.bill.portal.scrm.common.enums.EventType;
import com.bill.portal.scrm.core.annotation.ConditionalOnSuiteMode;
import org.springframework.stereotype.Component;

import java.util.EnumMap;
import java.util.Map;

/**
 * 服务商授权生命周期事件分发器（仅 SUITE 模式装配）
 * <p>
 * 只处理服务商代开发授权生命周期类 InfoType 推送：
 * suite_ticket / create_auth / change_auth / cancel_auth / reset_permanent_code。
 * 与业务事件分发器 {@link WxEventDispatcher} 职责独立，业务事件不得路由到此处。
 */
@Component
@ConditionalOnSuiteMode
public class SuiteLifecycleEventDispatcher {

    private final Map<EventType, WxEventHandler> handlerMap;

    public SuiteLifecycleEventDispatcher(SuiteTicketHandler suiteTicketHandler,
                                         CreateAuthHandler createAuthHandler,
                                         ChangeAuthHandler changeAuthHandler,
                                         CancelAuthHandler cancelAuthHandler,
                                         ResetPermanentCodeHandler resetPermanentCodeHandler) {
        handlerMap = new EnumMap<>(EventType.class);
        handlerMap.put(EventType.SUITE_TICKET, suiteTicketHandler);
        handlerMap.put(EventType.CREATE_AUTH, createAuthHandler);
        handlerMap.put(EventType.CHANGE_AUTH, changeAuthHandler);
        handlerMap.put(EventType.CANCEL_AUTH, cancelAuthHandler);
        handlerMap.put(EventType.RESET_PERMANENT_CODE, resetPermanentCodeHandler);
    }

    /**
     * 分发授权生命周期事件
     *
     * @param eventType 生命周期事件类型（InfoType）
     * @param payload   SuiteWxCallbackPayload
     */
    public void dispatch(EventType eventType, Object payload) {
        WxEventHandler handler = handlerMap.get(eventType);
        // 回调线程无登录上下文，userId 为空时数据权限按拒绝处理（fail-closed）；
        // 回调属系统级操作，本次处理全量放行
        DataScopeBroker.skip(() -> handler.handle(payload));
    }
}
