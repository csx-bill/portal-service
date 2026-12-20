package com.bill.portal.mall.pay.controller;

import com.bill.portal.common.core.model.R;
import com.bill.portal.mall.content.service.IMallI18nConfigService;
import com.bill.portal.mall.pay.service.MallWxSubscribeService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 小程序公开配置接口
 */
@Tag(name = "商城-小程序配置")
@RestController
@RequestMapping("/mall/app/public/config")
@RequiredArgsConstructor
public class MallAppConfigController {

    private final MallWxSubscribeService subscribeService;
    private final IMallI18nConfigService i18nConfigService;

    @GetMapping("/i18n")
    @Operation(summary = "小程序语言配置", description = "后台默认语言；小程序用户手动选择的语言优先级更高")
    public R<Map<String, Object>> i18nConfig() {
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("defaultLocale", i18nConfigService.getDefaultLocale());
        result.put("supportedLocales", i18nConfigService.supportedLocales());
        return R.success(result);
    }

    @GetMapping("/subscribe")
    @Operation(summary = "订阅消息模板配置", description = "小程序端下单前请求订阅消息授权使用")
    public R<Map<String, Object>> subscribeConfig() {
        List<String> ids = subscribeService.templateIds();
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("enabled", subscribeService.isEnabled() && !ids.isEmpty());
        result.put("templateIds", ids);
        return R.success(result);
    }
}
