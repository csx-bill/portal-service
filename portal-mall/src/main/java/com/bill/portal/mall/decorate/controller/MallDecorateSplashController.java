package com.bill.portal.mall.decorate.controller;

import cn.dev33.satoken.annotation.SaCheckPermission;
import com.bill.portal.common.core.model.R;
import com.bill.portal.mall.decorate.req.DecorateSplashReq;
import com.bill.portal.mall.decorate.service.IMallDecorateSplashService;
import com.bill.portal.mall.decorate.vo.DecorateSplashVo;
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
 * 开屏广告接口
 */
@Tag(name = "商城-开屏广告")
@Validated
@RestController
@RequestMapping("/mall/decorate/splash")
@AllArgsConstructor
public class MallDecorateSplashController {

    private final IMallDecorateSplashService splashService;

    @GetMapping
    @SaCheckPermission("splashAd:list")
    @Operation(summary = "开屏广告设置", description = "还没有保存过时返回默认值")
    public R<DecorateSplashVo> get() {
        return R.success(splashService.get());
    }

    @PutMapping
    @SaCheckPermission("splashAd:update")
    @Operation(summary = "保存开屏广告", description = "开关、展示时长、展示间隔与广告图列表（按顺序，最多 5 张）")
    public R<Boolean> save(@Valid @RequestBody DecorateSplashReq req) {
        splashService.save(req);
        return R.success(true);
    }
}
