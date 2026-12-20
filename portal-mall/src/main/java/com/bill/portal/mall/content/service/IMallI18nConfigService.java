package com.bill.portal.mall.content.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.bill.portal.mall.content.entity.MallI18nConfig;

import java.util.List;

/**
 * 商城语言配置 Service
 */
public interface IMallI18nConfigService extends IService<MallI18nConfig> {

    List<String> supportedLocales();

    String getDefaultLocale();

    void updateDefaultLocale(String defaultLocale);
}
