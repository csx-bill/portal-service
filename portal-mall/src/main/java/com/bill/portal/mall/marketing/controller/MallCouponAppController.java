package com.bill.portal.mall.marketing.controller;

import cn.dev33.satoken.annotation.SaCheckLogin;
import com.bill.portal.common.core.model.R;
import com.bill.portal.mall.marketing.service.IMallCouponUserService;
import com.bill.portal.mall.marketing.vo.UserCouponVo;
import com.bill.portal.mall.user.support.MallUserAuth;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.AllArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 小程序优惠券接口（登录）
 */
@Tag(name = "商城-我的优惠券")
@RestController
@RequestMapping("/mall/coupon")
@AllArgsConstructor
public class MallCouponAppController {

    private final IMallCouponUserService couponUserService;

    @PostMapping("/{id:\\d+}/receive")
    @SaCheckLogin
    @Operation(summary = "领取优惠券", description = "每人每券限领一张")
    public R<String> receive(@PathVariable("id") Long id) {
        Long userCouponId = couponUserService.receive(MallUserAuth.currentUserId(), id);
        return R.success(String.valueOf(userCouponId));
    }

    @GetMapping("/my")
    @SaCheckLogin
    @Operation(summary = "我的优惠券", description = "status：0 未使用，1 已使用，2 已过期，不传为全部")
    public R<List<UserCouponVo>> my(@RequestParam(value = "status", required = false) Integer status) {
        return R.success(couponUserService.my(MallUserAuth.currentUserId(), status));
    }
}