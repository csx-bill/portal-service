package com.bill.portal.mall.decorate.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.bill.portal.mall.decorate.entity.MallDecorateSplash;
import com.bill.portal.mall.decorate.req.DecorateSplashReq;
import com.bill.portal.mall.decorate.vo.DecorateSplashVo;

/**
 * 开屏广告 Service
 */
public interface IMallDecorateSplashService extends IService<MallDecorateSplash> {

    /**
     * 开屏广告设置；还没有保存过时返回默认值（关闭、15 秒、1 小时、无广告图）
     */
    DecorateSplashVo get();

    /**
     * 保存开屏广告设置（每个租户一行，重复保存为覆盖）
     */
    void save(DecorateSplashReq req);
}
