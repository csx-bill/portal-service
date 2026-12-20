package com.bill.portal.mall.points.controller;

import cn.dev33.satoken.annotation.SaCheckLogin;
import com.bill.portal.common.core.model.R;
import com.bill.portal.mall.points.service.IMallPointsService;
import com.bill.portal.mall.points.vo.PointsLogVo;
import com.bill.portal.mall.points.vo.PointsSignVo;
import com.bill.portal.mall.points.vo.PointsSummaryVo;
import com.bill.portal.mall.user.support.MallUserAuth;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.AllArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 小程序积分接口（登录）
 */
@Tag(name = "商城-我的积分")
@RestController
@RequestMapping("/mall/points")
@AllArgsConstructor
public class MallPointsController {

    private final IMallPointsService pointsService;

    @GetMapping("/summary")
    @SaCheckLogin
    @Operation(summary = "我的积分与积分规则")
    public R<PointsSummaryVo> summary() {
        return R.success(pointsService.summary(MallUserAuth.currentUserId()));
    }

    @GetMapping("/log")
    @SaCheckLogin
    @Operation(summary = "我的积分流水", description = "最近 100 条")
    public R<List<PointsLogVo>> logs() {
        return R.success(pointsService.logs(MallUserAuth.currentUserId()));
    }

    @GetMapping("/sign")
    @SaCheckLogin
    @Operation(summary = "签到信息", description = "是否开启、今日是否签到、连续天数、本月已签日期")
    public R<PointsSignVo> signInfo() {
        return R.success(pointsService.signInfo(MallUserAuth.currentUserId()));
    }

    @PostMapping("/sign")
    @SaCheckLogin
    @Operation(summary = "每日签到", description = "每日一次，按积分规则的签到奖励发放积分")
    public R<PointsSignVo> sign() {
        return R.success(pointsService.sign(MallUserAuth.currentUserId()));
    }
}
