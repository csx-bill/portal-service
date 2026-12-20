package com.bill.portal.mall.order.controller;

import cn.dev33.satoken.annotation.SaCheckPermission;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.bill.portal.common.core.model.R;
import com.bill.portal.mall.order.entity.MallOrder;
import com.bill.portal.mall.order.entity.MallOrderStatus;
import com.bill.portal.mall.order.req.AdminOrderPageQuery;
import com.bill.portal.mall.order.req.OrderMarkReq;
import com.bill.portal.mall.order.req.OrderPriceReq;
import com.bill.portal.mall.order.req.OrderRefundReq;
import com.bill.portal.mall.order.req.OrderRefuseReq;
import com.bill.portal.mall.order.req.OrderSendReq;
import com.bill.portal.mall.order.req.OrderTrackingReq;
import com.bill.portal.mall.order.service.IMallOrderService;
import com.bill.portal.mall.order.vo.OrderCountVo;
import com.bill.portal.mall.order.vo.OrderLogVo;
import com.bill.portal.mall.order.vo.OrderVo;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 订单管理端接口（web-mall 管理端，sys_user 令牌 + RBAC 权限码）
 */
@Tag(name = "商城-订单管理")
@Validated
@RestController
@RequestMapping("/mall/order/admin")
@AllArgsConstructor
public class MallOrderAdminController {

    private final IMallOrderService orderService;

    @GetMapping("/page")
    @SaCheckPermission("order:list")
    @Operation(summary = "订单分页", description = "页签 + 订单号 / 物流单号 / 用户 / 创建时间搜索，id 倒序")
    public R<IPage<OrderVo>> page(@ParameterObject Page<MallOrder> page,
                                  @ParameterObject AdminOrderPageQuery query) {
        return R.success(orderService.adminPage(page, query));
    }

    @GetMapping("/status/count")
    @SaCheckPermission("order:list")
    @Operation(summary = "各页签数量", description = "数量随订单号 / 物流单号 / 用户 / 创建时间搜索条件变化")
    public R<OrderCountVo> statusCount(@ParameterObject AdminOrderPageQuery query) {
        return R.success(orderService.statusCount(query));
    }

    @GetMapping("/{orderNo}")
    @SaCheckPermission("order:info")
    @Operation(summary = "订单详情", description = "含商品明细与用户信息")
    public R<OrderVo> detail(@PathVariable("orderNo") String orderNo) {
        return R.success(orderService.adminDetail(orderNo));
    }

    @PostMapping("/{orderNo}/send")
    @SaCheckPermission("order:send")
    @Operation(summary = "发送货", description = "express 快递 / send 送货 / fictitious 虚拟；订单状态改为待收货")
    public R<Boolean> send(@PathVariable("orderNo") String orderNo,
                           @Valid @RequestBody OrderSendReq req) {
        orderService.send(orderNo, req);
        return R.success(true);
    }

    @PostMapping("/{orderNo}/tracking")
    @SaCheckPermission("order:tracking")
    @Operation(summary = "修改运单号", description = "仅待收货订单，按订单发货类型更新快递 / 送货信息")
    public R<Boolean> tracking(@PathVariable("orderNo") String orderNo,
                               @Valid @RequestBody OrderTrackingReq req) {
        orderService.tracking(orderNo, req);
        return R.success(true);
    }

    @PostMapping("/{orderNo}/mark")
    @SaCheckPermission("order:mark")
    @Operation(summary = "订单备注")
    public R<Boolean> mark(@PathVariable("orderNo") String orderNo,
                           @Valid @RequestBody OrderMarkReq req) {
        orderService.mark(orderNo, req.getRemark());
        return R.success(true);
    }

    @PostMapping("/{orderNo}/price")
    @SaCheckPermission("order:price")
    @Operation(summary = "订单改价", description = "仅未支付且未改价过；记录改价前金额")
    public R<Boolean> price(@PathVariable("orderNo") String orderNo,
                            @Valid @RequestBody OrderPriceReq req) {
        orderService.price(orderNo, req);
        return R.success(true);
    }

    @PostMapping("/{orderNo}/refund")
    @SaCheckPermission("order:refund")
    @Operation(summary = "立即退款", description = "退款金额不大于实际支付；余额退回并回滚库存")
    public R<Boolean> refund(@PathVariable("orderNo") String orderNo,
                             @Valid @RequestBody OrderRefundReq req) {
        orderService.refund(orderNo, req);
        return R.success(true);
    }

    @PostMapping("/{orderNo}/refund/refuse")
    @SaCheckPermission("order:refund:refuse")
    @Operation(summary = "拒绝退款")
    public R<Boolean> refundRefuse(@PathVariable("orderNo") String orderNo,
                                   @Valid @RequestBody OrderRefuseReq req) {
        orderService.refundRefuse(orderNo, req);
        return R.success(true);
    }

    @PostMapping("/{orderNo}/refund/agree-return")
    @SaCheckPermission("order:refund")
    @Operation(summary = "同意退货", description = "退货退款申请通过后等待买家填写退货物流")
    public R<Boolean> agreeReturn(@PathVariable("orderNo") String orderNo) {
        orderService.agreeReturn(orderNo);
        return R.success(true);
    }

    @DeleteMapping("/{orderNo}")
    @SaCheckPermission("order:delete")
    @Operation(summary = "删除订单", description = "须用户先删除")
    public R<Boolean> delete(@PathVariable("orderNo") String orderNo) {
        orderService.adminDelete(orderNo);
        return R.success(true);
    }

    @GetMapping("/{orderNo}/logs")
    @SaCheckPermission("order:status:list")
    @Operation(summary = "订单操作记录", description = "id 倒序")
    public R<IPage<OrderLogVo>> logs(@ParameterObject Page<MallOrderStatus> page,
                                     @PathVariable("orderNo") String orderNo) {
        return R.success(orderService.logs(page, orderNo));
    }
}