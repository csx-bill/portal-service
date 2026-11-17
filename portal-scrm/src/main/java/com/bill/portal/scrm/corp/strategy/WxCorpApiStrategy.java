package com.bill.portal.scrm.corp.strategy;

import me.chanjar.weixin.cp.api.WxCpService;


/**
 * 企微客户(外部联系人) API 策略接口
 * 作用：在业务层屏蔽底层 API 的调用差异 (自建应用 vs 服务商)
 */
public interface WxCorpApiStrategy {

    /**
     * @param corpId 企业ID
     * @return
     */
    WxCpService getWxCpService(String corpId);

    /**
     * 失效指定企业的 WxCpService 缓存
     * 服务商模式下实例按 corpId 复用且持有 secret，重置永久授权码后必须调用；
     * 自建应用模式走 starter 托管实例，默认无需处理
     *
     * @param corpId 企业ID
     */
    default void evictWxCpService(String corpId) {
        // 默认无缓存实现
    }

}
