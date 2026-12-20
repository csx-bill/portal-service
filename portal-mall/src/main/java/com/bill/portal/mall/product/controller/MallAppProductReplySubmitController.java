package com.bill.portal.mall.product.controller;

import cn.dev33.satoken.annotation.SaCheckLogin;
import com.bill.portal.common.core.model.R;
import com.bill.portal.mall.product.req.AppProductReplySubmitReq;
import com.bill.portal.mall.product.service.IMallProductReplyService;
import com.bill.portal.mall.user.support.MallUserAuth;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 小程序订单商品评价（登录）
 */
@Tag(name = "商城-小程序商品评价")
@Validated
@RestController
@RequestMapping("/mall/app/product/reply")
@AllArgsConstructor
public class MallAppProductReplySubmitController {

    private final IMallProductReplyService productReplyService;

    @PostMapping
    @SaCheckLogin
    @Operation(summary = "提交订单商品评价", description = "订单确认收货后可按订单+商品评价一次")
    public R<Long> submit(@Valid @RequestBody AppProductReplySubmitReq req) {
        return R.success(productReplyService.submitByUser(MallUserAuth.currentUserId(), req));
    }
}
