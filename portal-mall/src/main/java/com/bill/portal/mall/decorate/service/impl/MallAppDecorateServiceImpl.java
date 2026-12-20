package com.bill.portal.mall.decorate.service.impl;

import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;
import com.bill.portal.common.core.exception.CheckedException;
import com.bill.portal.mall.decorate.entity.MallDecorateTheme;
import com.bill.portal.mall.decorate.service.IMallAppDecorateService;
import com.bill.portal.mall.decorate.service.IMallDecorateSplashService;
import com.bill.portal.mall.decorate.service.IMallDecorateThemeService;
import com.bill.portal.mall.decorate.vo.AppDecoratePageVo;
import com.bill.portal.mall.decorate.vo.DecorateSplashVo;
import com.bill.portal.mall.decorate.vo.DecorateThemePageVo;
import com.bill.portal.mall.decorate.vo.DecorateUsingThemeVo;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.Collections;
import java.util.Map;
import java.util.Set;

/**
 * 小程序装修 Service 实现
 */
@Service
@RequiredArgsConstructor
public class MallAppDecorateServiceImpl implements IMallAppDecorateService {

    private static final Set<String> PAGE_TYPES = Set.of("home", "category", "detail", "user");

    private final IMallDecorateThemeService themeService;

    private final IMallDecorateSplashService splashService;

    @Override
    public AppDecoratePageVo page(String type) {
        String pageType = normalizeType(type);
        DecorateUsingThemeVo using = themeService.using();
        DecorateThemePageVo page = themeService.page(using.getId(), pageType);

        AppDecoratePageVo vo = new AppDecoratePageVo();
        vo.setThemeId(using.getId());
        vo.setThemeColor(using.getThemeColor());
        vo.setGradientColor(using.getGradientColor());
        vo.setSubColor(using.getSubColor());
        vo.setType(page.getType());
        vo.setData(page.getData());
        vo.setUpdateTime(page.getUpdateTime());
        return vo;
    }

    @Override
    public AppDecoratePageVo micro(Long id) {
        MallDecorateTheme micro = id == null ? null : themeService.getById(id);
        if (micro == null || !"micro".equals(micro.getPageType())) {
            throw new CheckedException("微页面不存在");
        }
        DecorateUsingThemeVo using = themeService.using();
        DecorateThemePageVo page = themeService.page(id, "home");
        AppDecoratePageVo vo = new AppDecoratePageVo();
        vo.setTitle(micro.getTitle());
        vo.setThemeId(using.getId());
        vo.setThemeColor(using.getThemeColor());
        vo.setGradientColor(using.getGradientColor());
        vo.setSubColor(using.getSubColor());
        vo.setType(page.getType());
        vo.setData(page.getData());
        vo.setUpdateTime(page.getUpdateTime());
        return vo;
    }

    @Override
    public DecorateUsingThemeVo theme() {
        return themeService.using();
    }

    @Override
    public Map<String, Object> tabBar() {
        DecorateUsingThemeVo using = themeService.using();
        DecorateThemePageVo page = themeService.page(using.getId(), "home");
        try {
            JSONObject value = JSONUtil.parseObj(page.getData()).getJSONObject("value");
            for (String key : value.keySet()) {
                JSONObject component = value.getJSONObject(key);
                if (component != null && "pageFoot".equals(component.getStr("name"))) {
                    return component;
                }
            }
        } catch (Exception ignored) {
            // 页面数据异常时返回空配置，小程序使用内置默认导航
        }
        return Collections.emptyMap();
    }

    @Override
    public DecorateSplashVo splash() {
        return splashService.get();
    }

    private String normalizeType(String type) {
        String value = StringUtils.hasText(type) ? type.trim() : "home";
        if (!PAGE_TYPES.contains(value)) {
            throw new CheckedException("未知的页面类型");
        }
        return value;
    }
}