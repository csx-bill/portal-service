package com.bill.portal.mall.pay.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.bill.portal.mall.pay.entity.MallWechatConfig;
import com.bill.portal.mall.pay.req.MiniAppConfigSaveReq;
import com.bill.portal.mall.pay.req.WechatPayConfigSaveReq;
import com.bill.portal.mall.pay.vo.MiniAppConfigVo;
import com.bill.portal.mall.pay.vo.WechatPayConfigVo;

/**
 * 商城微信配置 Service
 */
public interface IMallWechatConfigService extends IService<MallWechatConfig> {

    MiniAppConfigVo getMiniAppConfig();

    void saveMiniAppConfig(MiniAppConfigSaveReq req);

    WechatPayConfigVo getPayConfig();

    void savePayConfig(WechatPayConfigSaveReq req);
}
