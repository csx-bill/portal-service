package com.bill.portal.mall.pay.controller;

import cn.dev33.satoken.annotation.SaCheckPermission;
import com.bill.portal.common.core.model.R;
import com.bill.portal.mall.pay.req.MiniAppConfigSaveReq;
import com.bill.portal.mall.pay.req.WechatPayConfigSaveReq;
import com.bill.portal.mall.pay.service.IMallWechatConfigService;
import com.bill.portal.mall.pay.vo.MiniAppConfigVo;
import com.bill.portal.mall.pay.vo.WechatPayConfigVo;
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

/**
 * 商城配置管理端接口：小程序配置 / 微信支付配置
 */
@Tag(name = "商城-小程序与支付配置")
@Validated
@RestController
@RequestMapping("/mall/config")
@AllArgsConstructor
public class MallWechatConfigAdminController {

    private final IMallWechatConfigService wechatConfigService;

    @GetMapping("/miniapp")
    @SaCheckPermission("mallConfig:list")
    @Operation(summary = "获取小程序配置")
    public R<MiniAppConfigVo> miniAppConfig() {
        return R.success(wechatConfigService.getMiniAppConfig());
    }

    @PutMapping("/miniapp")
    @SaCheckPermission("mallConfig:miniapp:update")
    @Operation(summary = "保存小程序配置")
    public R<Boolean> saveMiniAppConfig(@Valid @RequestBody MiniAppConfigSaveReq req) {
        wechatConfigService.saveMiniAppConfig(req);
        return R.success(true);
    }

    @GetMapping("/pay")
    @SaCheckPermission("mallConfig:list")
    @Operation(summary = "获取微信支付配置")
    public R<WechatPayConfigVo> payConfig() {
        return R.success(wechatConfigService.getPayConfig());
    }

    @PutMapping("/pay")
    @SaCheckPermission("mallConfig:pay:update")
    @Operation(summary = "保存微信支付配置")
    public R<Boolean> savePayConfig(@Valid @RequestBody WechatPayConfigSaveReq req) {
        wechatConfigService.savePayConfig(req);
        return R.success(true);
    }
}
