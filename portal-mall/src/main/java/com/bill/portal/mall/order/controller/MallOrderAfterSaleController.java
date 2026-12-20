package com.bill.portal.mall.order.controller;

import cn.dev33.satoken.annotation.SaCheckLogin;
import cn.dev33.satoken.annotation.SaCheckPermission;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.bill.portal.common.core.model.R;
import com.bill.portal.mall.order.entity.MallOrderRefund;
import com.bill.portal.mall.order.req.OrderRefundApplyReq;
import com.bill.portal.mall.order.service.IMallOrderAfterSaleService;
import com.bill.portal.mall.order.vo.OrderRefundVo;
import com.bill.portal.mall.user.support.MallUserAuth;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

/**
 * 订单售后单接口（用户侧 + 管理端，多次部分退款）
 */
@Tag(name = "商城-订单售后")
@Validated
@RestController
@RequestMapping("/mall/order")
@RequiredArgsConstructor
public class MallOrderAfterSaleController {

    private final IMallOrderAfterSaleService afterSaleService;

    // ==================== 用户侧 ====================

    @PostMapping("/{orderNo}/after-sale")
    @SaCheckLogin
    @Operation(summary = "申请售后单", description = "按商品项/数量申请，支持多次部分退款")
    public R<OrderRefundVo> userCreate(@PathVariable("orderNo") String orderNo,
                                       @Valid @RequestBody OrderRefundApplyReq req) {
        return R.success(afterSaleService.userCreate(MallUserAuth.currentUserId(), orderNo, req));
    }

    @GetMapping("/{orderNo}/after-sales")
    @SaCheckLogin
    @Operation(summary = "订单售后单列表")
    public R<List<OrderRefundVo>> userList(@PathVariable("orderNo") String orderNo) {
        return R.success(afterSaleService.userList(MallUserAuth.currentUserId(), orderNo));
    }

    @PostMapping("/after-sale/{id:\\d+}/return")
    @SaCheckLogin
    @Operation(summary = "填写退货物流")
    public R<Boolean> userSubmitReturn(@PathVariable("id") Long id,
                                       @RequestBody Map<String, String> body) {
        afterSaleService.userSubmitReturn(MallUserAuth.currentUserId(), id,
                body.get("deliveryName"), body.get("deliveryId"));
        return R.success(true);
    }

    @PostMapping("/after-sale/{id:\\d+}/cancel")
    @SaCheckLogin
    @Operation(summary = "取消待审核售后单")
    public R<Boolean> userCancel(@PathVariable("id") Long id) {
        afterSaleService.userCancel(MallUserAuth.currentUserId(), id);
        return R.success(true);
    }

    // ==================== 管理端 ====================

    @GetMapping("/admin/after-sale/page")
    @SaCheckPermission("order:list")
    @Operation(summary = "售后单分页")
    public R<IPage<OrderRefundVo>> adminPage(@ParameterObject Page<MallOrderRefund> page,
                                             @RequestParam(value = "refundNo", required = false) String refundNo,
                                             @RequestParam(value = "orderNo", required = false) String orderNo,
                                             @RequestParam(value = "status", required = false) Integer status) {
        return R.success(afterSaleService.adminPage(page, refundNo, orderNo, status));
    }

    @GetMapping("/admin/after-sale/{id:\\d+}")
    @SaCheckPermission("order:list")
    @Operation(summary = "售后单详情")
    public R<OrderRefundVo> adminDetail(@PathVariable("id") Long id) {
        return R.success(afterSaleService.adminDetail(id));
    }

    @PostMapping("/admin/after-sale/{id:\\d+}/agree-return")
    @SaCheckPermission("order:refund")
    @Operation(summary = "同意退货")
    public R<Boolean> adminAgreeReturn(@PathVariable("id") Long id) {
        afterSaleService.adminAgreeReturn(id);
        return R.success(true);
    }

    @PostMapping("/admin/after-sale/{id:\\d+}/reject")
    @SaCheckPermission("order:refund:refuse")
    @Operation(summary = "拒绝售后")
    public R<Boolean> adminReject(@PathVariable("id") Long id,
                                  @RequestBody Map<String, String> body) {
        afterSaleService.adminReject(id, body.get("remark"));
        return R.success(true);
    }

    @PostMapping("/admin/after-sale/{id:\\d+}/refund")
    @SaCheckPermission("order:refund")
    @Operation(summary = "售后退款")
    public R<Boolean> adminRefund(@PathVariable("id") Long id,
                                  @RequestBody(required = false) Map<String, String> body) {
        afterSaleService.adminRefund(id, body == null ? null : body.get("remark"));
        return R.success(true);
    }
}
