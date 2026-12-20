package com.bill.portal.mall.content.service.impl;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.bill.portal.common.core.exception.CheckedException;
import com.bill.portal.mall.content.entity.MallI18nConfig;
import com.bill.portal.mall.content.mapper.MallI18nConfigMapper;
import com.bill.portal.mall.content.service.IMallI18nConfigService;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.List;

/**
 * 商城语言配置 Service 实现
 */
@Service
public class MallI18nConfigServiceImpl extends ServiceImpl<MallI18nConfigMapper, MallI18nConfig>
        implements IMallI18nConfigService {

    private static final List<String> SUPPORTED_LOCALES = List.of("zh-CN", "en-US");
    private static final String FALLBACK_LOCALE = "zh-CN";

    @Override
    public List<String> supportedLocales() {
        return SUPPORTED_LOCALES;
    }

    @Override
    public String getDefaultLocale() {
        MallI18nConfig config = currentConfig();
        return normalize(config == null ? null : config.getDefaultLocale());
    }

    @Override
    public void updateDefaultLocale(String defaultLocale) {
        if (!StringUtils.hasText(defaultLocale) || !SUPPORTED_LOCALES.contains(defaultLocale)) {
            throw new CheckedException("不支持的默认语言");
        }
        MallI18nConfig config = currentConfig();
        if (config == null) {
            config = new MallI18nConfig();
            config.setDefaultLocale(defaultLocale);
            super.save(config);
            return;
        }
        config.setDefaultLocale(defaultLocale);
        super.updateById(config);
    }

    private MallI18nConfig currentConfig() {
        List<MallI18nConfig> list = super.list(Wrappers.<MallI18nConfig>lambdaQuery()
                .orderByAsc(MallI18nConfig::getId)
                .last("limit 1"));
        return list.isEmpty() ? null : list.get(0);
    }

    private String normalize(String locale) {
        if (locale != null && SUPPORTED_LOCALES.contains(locale)) {
            return locale;
        }
        return FALLBACK_LOCALE;
    }
}
