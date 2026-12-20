package com.bill.portal.mall.marketing.controller;

import cn.dev33.satoken.annotation.SaCheckLogin;
import com.bill.portal.common.core.model.R;
import com.bill.portal.mall.marketing.service.IMallBargainUserService;
import com.bill.portal.mall.marketing.vo.AppBargainRecordVo;
import com.bill.portal.mall.user.support.MallUserAuth;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.AllArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 小程序砍价参与接口（登录）
 */
@Tag(name = "商城-我的砍价")
@RestController
@RequestMapping("/mall/bargain")
@AllArgsConstructor
public class MallBargainAppController {

    private final IMallBargainUserService bargainUserService;

    @PostMapping("/{id:\\d+}/start")
    @SaCheckLogin
    @Operation(summary = "发起砍价")
    public R<AppBargainRecordVo> start(@PathVariable("id") Long id) {
        return R.success(bargainUserService.start(MallUserAuth.currentUserId(), id));
    }

    @PostMapping("/help/{recordId:\\d+}")
    @SaCheckLogin
    @Operation(summary = "帮好友砍价")
    public R<AppBargainRecordVo> help(@PathVariable("recordId") Long recordId) {
        return R.success(bargainUserService.help(MallUserAuth.currentUserId(), recordId));
    }

    @GetMapping("/record/{recordId:\\d+}")
    @SaCheckLogin
    @Operation(summary = "我的砍价记录")
    public R<AppBargainRecordVo> record(@PathVariable("recordId") Long recordId) {
        return R.success(bargainUserService.record(MallUserAuth.currentUserId(), recordId));
    }

    @GetMapping("/my/{bargainId:\\d+}")
    @SaCheckLogin
    @Operation(summary = "某活动下我的最新砍价记录")
    public R<AppBargainRecordVo> my(@PathVariable("bargainId") Long bargainId) {
        return R.success(bargainUserService.myRecord(MallUserAuth.currentUserId(), bargainId));
    }
}