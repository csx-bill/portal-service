package com.bill.portal.mall.content.controller;

import cn.dev33.satoken.annotation.SaCheckPermission;
import com.bill.portal.common.core.model.R;
import com.bill.portal.mall.content.req.I18nConfigSaveReq;
import com.bill.portal.mall.content.service.IMallI18nConfigService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * 语言配置管理端接口
 */
@Tag(name = "商城-语言配置")
@Validated
@RestController
@RequestMapping("/mall/i18n/config")
@AllArgsConstructor
public class MallI18nConfigController {

    private final IMallI18nConfigService i18nConfigService;

    @GetMapping
    @SaCheckPermission("i18nConfig:list")
    @Operation(summary = "获取语言配置")
    public R<Map<String, Object>> detail() {
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("defaultLocale", i18nConfigService.getDefaultLocale());
        result.put("supportedLocales", i18nConfigService.supportedLocales());
        return R.success(result);
    }

    @PutMapping
    @SaCheckPermission("i18nConfig:update")
    @Operation(summary = "修改后台默认语言")
    public R<Boolean> update(@Valid @RequestBody I18nConfigSaveReq req) {
        i18nConfigService.updateDefaultLocale(req.getDefaultLocale().trim());
        return R.success(true);
    }
}
