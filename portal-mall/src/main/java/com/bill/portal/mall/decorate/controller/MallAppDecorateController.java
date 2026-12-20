package com.bill.portal.mall.decorate.controller;

import com.bill.portal.common.core.model.R;
import com.bill.portal.mall.decorate.service.IMallAppDecorateService;
import com.bill.portal.mall.decorate.vo.AppDecoratePageVo;
import com.bill.portal.mall.decorate.vo.DecorateSplashVo;
import com.bill.portal.mall.decorate.vo.DecorateUsingThemeVo;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.AllArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

/**
 * 小程序装修接口（匿名，租户与客户端拦截仍生效）
 */
@Tag(name = "商城-小程序装修")
@RestController
@RequestMapping("/mall/app/public/decorate")
@AllArgsConstructor
public class MallAppDecorateController {

    private final IMallAppDecorateService appDecorateService;

    @GetMapping("/page")
    @Operation(summary = "装修页面", description = "type：home 首页（默认）/ category 分类页 / detail 详情页 / user 个人中心页")
    public R<AppDecoratePageVo> page(@RequestParam(value = "type", required = false) String type) {
        return R.success(appDecorateService.page(type));
    }

    @GetMapping("/micro/{id:\\d+}")
    @Operation(summary = "微页面装修数据", description = "按微页面主题ID读取专题页面内容")
    public R<AppDecoratePageVo> micro(@PathVariable("id") Long id) {
        return R.success(appDecorateService.micro(id));
    }

    @GetMapping("/theme")
    @Operation(summary = "当前主题与全局主题色", description = "themeColor / gradientColor / subColor，供小程序整站换肤")
    public R<DecorateUsingThemeVo> theme() {
        return R.success(appDecorateService.theme());
    }

    @GetMapping("/tabbar")
    @Operation(summary = "首页底部导航", description = "装修页 pageFoot 组件的原始配置，供小程序自定义 TabBar 使用")
    public R<Map<String, Object>> tabBar() {
        return R.success(appDecorateService.tabBar());
    }

    @GetMapping("/splash")
    @Operation(summary = "开屏广告", description = "开关、展示时长、展示间隔与广告图列表")
    public R<DecorateSplashVo> splash() {
        return R.success(appDecorateService.splash());
    }
}