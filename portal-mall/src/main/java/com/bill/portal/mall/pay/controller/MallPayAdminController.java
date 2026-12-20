package com.bill.portal.mall.pay.controller;

import cn.dev33.satoken.annotation.SaCheckPermission;
import com.bill.portal.common.core.model.R;
import com.bill.portal.mall.pay.service.MallWechatPayReconcileService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 微信支付管理端接口（对账）
 */
@Tag(name = "商城-支付管理")
@RestController
@RequestMapping("/mall/pay/admin")
@RequiredArgsConstructor
public class MallPayAdminController {

    private final MallWechatPayReconcileService reconcileService;

    @PostMapping("/wechat/reconcile")
    @SaCheckPermission("order:list")
    @Operation(summary = "手动触发微信支付/退款对账")
    public R<MallWechatPayReconcileService.ReconcileSummary> reconcile() {
        return R.success(reconcileService.reconcile());
    }
}
