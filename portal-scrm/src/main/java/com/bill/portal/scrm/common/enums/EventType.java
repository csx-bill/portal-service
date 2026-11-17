package com.bill.portal.scrm.common.enums;

import lombok.Getter;
import me.chanjar.weixin.cp.constant.WxCpConsts;

/**
 * 企微事件类型枚举
 */
@Getter
public enum EventType {

    CHANGE_CONTACT(WxCpConsts.EventType.CHANGE_CONTACT, "成员变更通知"),
    CHANGE_EXTERNAL_CONTACT(WxCpConsts.EventType.CHANGE_EXTERNAL_CONTACT, "外部联系人变更"),
    CHANGE_EXTERNAL_CHAT(WxCpConsts.EventType.CHANGE_EXTERNAL_CHAT,"外部群变更"),
    CHANGE_EXTERNAL_TAG(WxCpConsts.EventType.CHANGE_EXTERNAL_TAG, "企业客户标签变更"),

    // ============ 服务商代开发（SUITE 模式）InfoType 事件，仅服务商回调推送携带 ============
    SUITE_TICKET("suite_ticket", "推送suite_ticket"),
    CREATE_AUTH("create_auth", "授权成功通知"),
    CHANGE_AUTH("change_auth", "变更授权通知"),
    CANCEL_AUTH("cancel_auth", "取消授权通知"),
    RESET_PERMANENT_CODE("reset_permanent_code", "重置永久授权码通知");

    private final String code;
    private final String desc;

    EventType(String code, String desc) {
        this.code = code;
        this.desc = desc;
    }

    /**
     * 判断是否为服务商代开发授权生命周期类 InfoType 事件
     * （推送suite_ticket / 授权成功 / 变更授权 / 取消授权 / 重置永久授权码）
     * 该类推送 MsgType 为空、Event 为空，仅 InfoType 有值，需与业务 Event 事件分流处理
     */
    public static boolean isSuiteInfoType(String infoType) {
        if (infoType == null) {
            return false;
        }
        return SUITE_TICKET.code.equals(infoType)
                || CREATE_AUTH.code.equals(infoType)
                || CHANGE_AUTH.code.equals(infoType)
                || CANCEL_AUTH.code.equals(infoType)
                || RESET_PERMANENT_CODE.code.equals(infoType);
    }

    /**
     * 核心方法：判断企微传来的 eventType 是否在我们要处理的枚举列表中
     */
    public static boolean isHandleEvent(String eventType) {
        if (eventType == null) return false;
        for (EventType value : values()) {
            if (value.getCode().equals(eventType)) {
                return true;
            }
        }
        return false;
    }

    public static EventType of(String code) {
        for (EventType e : values()) {
            if (e.code.equals(code)) {
                return e;
            }
        }
        throw new IllegalArgumentException("未知事件类型");
    }
}

