package com.bill.portal.mall.dashboard.controller;

import cn.dev33.satoken.annotation.SaCheckLogin;
import com.bill.portal.common.core.model.R;
import com.bill.portal.mall.dashboard.service.IMallDashboardService;
import com.bill.portal.mall.dashboard.vo.DashboardRankVo;
import com.bill.portal.mall.dashboard.vo.DashboardSummaryVo;
import com.bill.portal.mall.dashboard.vo.DashboardTrendVo;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 后台数据看板接口
 */
@Tag(name = "商城-数据看板")
@RestController
@RequestMapping("/mall/dashboard")
@RequiredArgsConstructor
@SaCheckLogin
public class MallDashboardController {

    private final IMallDashboardService dashboardService;

    @GetMapping("/summary")
    @Operation(summary = "汇总指标")
    public R<DashboardSummaryVo> summary() {
        return R.success(dashboardService.summary());
    }

    @GetMapping("/trend")
    @Operation(summary = "按日趋势", description = "days 默认 7，最大 30")
    public R<DashboardTrendVo> trend(@RequestParam(value = "days", required = false, defaultValue = "7") Integer days) {
        return R.success(dashboardService.trend(days == null ? 7 : days));
    }

    @GetMapping("/product-rank")
    @Operation(summary = "商品销量排行", description = "limit 默认 10，最大 50")
    public R<List<DashboardRankVo>> productRank(@RequestParam(value = "limit", required = false, defaultValue = "10") Integer limit) {
        return R.success(dashboardService.productRank(limit == null ? 10 : limit));
    }
}
