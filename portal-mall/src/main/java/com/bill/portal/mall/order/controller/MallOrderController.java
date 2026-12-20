package com.bill.portal.mall.order.controller;

import cn.dev33.satoken.annotation.SaCheckLogin;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.bill.portal.common.core.model.R;
import com.bill.portal.mall.order.entity.MallOrder;
import com.bill.portal.mall.order.req.OrderComputedReq;
import com.bill.portal.mall.order.req.OrderCreateReq;
import com.bill.portal.mall.order.req.OrderPreReq;
import com.bill.portal.mall.order.req.OrderRefundApplyReq;
import com.bill.portal.mall.order.req.OrderReturnReq;
import com.bill.portal.mall.order.service.IMallOrderService;
import com.bill.portal.mall.order.vo.OrderComputedVo;
import com.bill.portal.mall.order.vo.OrderPreVo;
import com.bill.portal.mall.order.vo.OrderVo;
import com.bill.portal.mall.order.vo.UserOrderCountVo;
import com.bill.portal.mall.user.support.MallUserAuth;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * 订单（商城用户侧，mall-mini 令牌；所有操作按 uid 校验归属）
 */
@Tag(name = "商城-订单")
@Validated
@RestController
@RequestMapping("/mall/order")
@AllArgsConstructor
public class MallOrderController {

    private final IMallOrderService orderService;

    @PostMapping("/pre")
    @SaCheckLogin
    @Operation(summary = "预下单", description = "购物车勾选或立即购买；按默认地址计算运费，返回预下单编号")
    public R<OrderPreVo> pre(@Valid @RequestBody OrderPreReq req) {
        return R.success(orderService.pre(MallUserAuth.currentUserId(), req));
    }

    @GetMapping("/pre/{preOrderNo}")
    @SaCheckLogin
    @Operation(summary = "回显预下单", description = "60 分钟内有效")
    public R<OrderPreVo> preInfo(@PathVariable("preOrderNo") String preOrderNo) {
        return R.success(orderService.preInfo(MallUserAuth.currentUserId(), preOrderNo));
    }

    @PostMapping("/computed")
    @SaCheckLogin
    @Operation(summary = "换地址重算金额", description = "按新的收货地址重新计算运费")
    public R<OrderComputedVo> computed(@Valid @RequestBody OrderComputedReq req) {
        return R.success(orderService.computed(MallUserAuth.currentUserId(), req));
    }

    @PostMapping
    @SaCheckLogin
    @Operation(summary = "提交订单", description = "校验库存与上架状态，扣库存并清空购物车；返回订单号")
    public R<String> create(@Valid @RequestBody OrderCreateReq req) {
        return R.success(orderService.create(MallUserAuth.currentUserId(), req));
    }

    @GetMapping("/list")
    @SaCheckLogin
    @Operation(summary = "我的订单", description = "type：0 未支付，1 待发货，2 待收货，3 待评价，4 已完成，-1 退款中，-2 已退款，-3 全部售后")
    public R<IPage<OrderVo>> list(@ParameterObject Page<MallOrder> page,
                                  @RequestParam(value = "type", required = false) Integer type) {
        return R.success(orderService.userPage(MallUserAuth.currentUserId(), page, type));
    }

    @GetMapping("/count")
    @SaCheckLogin
    @Operation(summary = "我的订单数量", description = "待付款 / 待发货 / 待收货 / 待评价 / 退款中 / 已退款")
    public R<UserOrderCountVo> count() {
        return R.success(orderService.userStatusCount(MallUserAuth.currentUserId()));
    }

    @GetMapping("/{orderNo}")
    @SaCheckLogin
    @Operation(summary = "订单详情", description = "校验归属")
    public R<OrderVo> detail(@PathVariable("orderNo") String orderNo) {
        return R.success(orderService.userDetail(MallUserAuth.currentUserId(), orderNo));
    }

    @PostMapping("/{orderNo}/cancel")
    @SaCheckLogin
    @Operation(summary = "取消订单", description = "仅未支付订单，取消后回滚库存")
    public R<Boolean> cancel(@PathVariable("orderNo") String orderNo) {
        orderService.cancel(MallUserAuth.currentUserId(), orderNo);
        return R.success(true);
    }

    @PostMapping("/{orderNo}/take")
    @SaCheckLogin
    @Operation(summary = "确认收货", description = "待收货 -> 待评价")
    public R<Boolean> take(@PathVariable("orderNo") String orderNo) {
        orderService.take(MallUserAuth.currentUserId(), orderNo);
        return R.success(true);
    }

    @PostMapping("/{orderNo}/delete")
    @SaCheckLogin
    @Operation(summary = "删除订单", description = "已收货 / 已完成且无退款处理中")
    public R<Boolean> delete(@PathVariable("orderNo") String orderNo) {
        orderService.userDelete(MallUserAuth.currentUserId(), orderNo);
        return R.success(true);
    }

    @PostMapping("/{orderNo}/refund")
    @SaCheckLogin
    @Operation(summary = "申请退款", description = "仅退款 / 退货退款，填写退款原因与金额")
    public R<Boolean> refund(@PathVariable("orderNo") String orderNo,
                             @Valid @RequestBody OrderRefundApplyReq req) {
        orderService.refundApply(MallUserAuth.currentUserId(), orderNo, req);
        return R.success(true);
    }

    @PostMapping("/{orderNo}/refund/return")
    @SaCheckLogin
    @Operation(summary = "填写退货物流", description = "退货退款且商家同意退货后填写")
    public R<Boolean> returnDelivery(@PathVariable("orderNo") String orderNo,
                                     @Valid @RequestBody OrderReturnReq req) {
        orderService.submitReturnDelivery(MallUserAuth.currentUserId(), orderNo,
                req.getDeliveryName(), req.getDeliveryId());
        return R.success(true);
    }
}