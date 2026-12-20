package com.bill.portal.mall.marketing.controller;

import cn.dev33.satoken.stp.StpUtil;
import com.bill.portal.common.core.model.R;
import com.bill.portal.mall.marketing.service.IMallCouponUserService;
import com.bill.portal.mall.marketing.vo.AppCouponVo;
import com.bill.portal.mall.user.support.MallUserAuth;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.AllArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 小程序优惠券公开接口（匿名；登录时标记已领取）
 */
@Tag(name = "商城-小程序优惠券")
@RestController
@RequestMapping("/mall/app/public/coupon")
@AllArgsConstructor
public class MallAppCouponController {

    private final IMallCouponUserService couponUserService;

    @GetMapping("/list")
    @Operation(summary = "可领取优惠券", description = "只返回开启、手动领取、在领取时间窗内且未领完的优惠券")
    public R<List<AppCouponVo>> list(@RequestParam(value = "limit", required = false) Integer limit) {
        return R.success(couponUserService.listAvailable(limit == null ? 20 : limit, currentUserId()));
    }

    @GetMapping("/byIds")
    @Operation(summary = "指定优惠券", description = "装修组件按指定 ID 读取启用中的手动领取券")
    public R<List<AppCouponVo>> byIds(@RequestParam("ids") String ids) {
        List<Long> idList = new java.util.ArrayList<>();
        if (ids != null && !ids.isBlank()) {
            for (String part : ids.split(",")) {
                String value = part.trim();
                if (value.isEmpty()) {
                    continue;
                }
                try {
                    idList.add(Long.valueOf(value));
                } catch (NumberFormatException ignored) {
                    // 忽略非法 ID
                }
            }
        }
        return R.success(couponUserService.listByIds(idList, currentUserId()));
    }

    private Long currentUserId() {
        try {
            if (StpUtil.isLogin()) {
                return MallUserAuth.currentUserId();
            }
        } catch (Exception e) {
            // 公开接口：非商城用户令牌按匿名处理
        }
        return null;
    }
}