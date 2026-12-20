package com.bill.portal.mall.decorate.service;

import com.bill.portal.mall.decorate.vo.AppDecoratePageVo;
import com.bill.portal.mall.decorate.vo.DecorateSplashVo;
import com.bill.portal.mall.decorate.vo.DecorateUsingThemeVo;

import java.util.Map;

/**
 * 小程序装修 Service
 */
public interface IMallAppDecorateService {

    /**
     * 当前使用主题的指定页面
     *
     * @param type home / category / detail / user
     */
    AppDecoratePageVo page(String type);

    /**
     * 微页面（专题页面）装修数据
     *
     * @param id 微页面对应的主题ID
     */
    AppDecoratePageVo micro(Long id);

    /**
     * 当前主题与全局主题色
     */
    DecorateUsingThemeVo theme();

    /**
     * 首页底部导航配置（装修页 pageFoot 组件原始 JSON）
     */
    Map<String, Object> tabBar();

    /**
     * 开屏广告配置
     */
    DecorateSplashVo splash();
}