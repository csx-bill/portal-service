package com.bill.portal.mall.order.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.bill.portal.mall.order.entity.MallOrder;
import com.bill.portal.mall.order.entity.MallOrderStatus;
import com.bill.portal.mall.order.req.AdminOrderPageQuery;
import com.bill.portal.mall.order.req.OrderComputedReq;
import com.bill.portal.mall.order.req.OrderCreateReq;
import com.bill.portal.mall.order.req.OrderPreReq;
import com.bill.portal.mall.order.req.OrderPriceReq;
import com.bill.portal.mall.order.req.OrderRefundApplyReq;
import com.bill.portal.mall.order.req.OrderRefundReq;
import com.bill.portal.mall.order.req.OrderRefuseReq;
import com.bill.portal.mall.order.req.OrderSendReq;
import com.bill.portal.mall.order.req.OrderTrackingReq;
import com.bill.portal.mall.order.vo.OrderComputedVo;
import com.bill.portal.mall.order.vo.OrderCountVo;
import com.bill.portal.mall.order.vo.OrderLogVo;
import com.bill.portal.mall.order.vo.OrderPayVo;
import com.bill.portal.mall.order.vo.OrderPreVo;
import com.bill.portal.mall.order.vo.OrderVo;
import com.bill.portal.mall.order.vo.UserOrderCountVo;

/**
 * 订单 Service：用户侧下单 / 支付 / 售后，管理端订单管理与发货退款
 */
public interface IMallOrderService extends IService<MallOrder> {

    // ==================== 用户侧 ====================

    /**
     * 预下单：校验商品与库存，按默认地址计算金额，缓存 60 分钟
     */
    OrderPreVo pre(Long userId, OrderPreReq req);

    /**
     * 回显预下单
     */
    OrderPreVo preInfo(Long userId, String preOrderNo);

    /**
     * 换收货地址重算金额
     */
    OrderComputedVo computed(Long userId, OrderComputedReq req);

    /**
     * 提交订单：扣库存、落订单/明细/日志、清购物车，返回订单号
     */
    String create(Long userId, OrderCreateReq req);

    /**
     * 用户订单分页
     *
     * @param type 0 未支付，1 待发货，2 待收货，3 待评价，4 已完成，-1 退款中，-2 已退款，-3 全部售后；
     *             为空查全部
     */
    IPage<OrderVo> userPage(Long userId, Page<MallOrder> page, Integer type);

    /**
     * 用户订单详情（校验归属）
     */
    OrderVo userDetail(Long userId, String orderNo);

    /**
     * 用户各状态订单数量（小程序我的/订单页签）
     */
    UserOrderCountVo userStatusCount(Long userId);

    /**
     * 取消未支付订单：标记删除、回滚库存
     */
    void cancel(Long userId, String orderNo);

    /**
     * 确认收货（待收货 -> 待评价）
     */
    void take(Long userId, String orderNo);

    /**
     * 用户删除订单（已收货 / 已完成且无退款处理中）
     */
    void userDelete(Long userId, String orderNo);

    /**
     * 申请退款（仅退款 / 退货退款）
     */
    void refundApply(Long userId, String orderNo, OrderRefundApplyReq req);

    /**
     * 买家填写退货物流（退货退款且商家已同意退货后）
     */
    void submitReturnDelivery(Long userId, String orderNo, String deliveryName, String deliveryId);

    /**
     * 商家同意退货（退货退款申请 -> 待退货）
     */
    void agreeReturn(String orderNo);

    /**
     * 支付订单：yue 余额支付；weixin 返回小程序调起支付参数（回调后置已支付）
     */
    OrderPayVo pay(Long userId, String orderNo, String payType);

    /**
     * 微信支付回调确认已支付（幂等）
     *
     * @param tenantId 微信下单时 attach 携带的租户
     */
    void markWechatPaid(String orderNo, Long tenantId, String transactionId);

    /**
     * 微信退款回调 / 对账确认退款结果（幂等）
     */
    void markWechatRefundResult(String orderNo, String outRefundNo, String refundStatus, Long tenantId);

    // ==================== 管理端 ====================

    /**
     * 管理端订单分页（页签 / 订单号 / 物流单号 / 用户搜索 / 创建时间）
     */
    IPage<OrderVo> adminPage(Page<MallOrder> page, AdminOrderPageQuery query);

    /**
     * 管理端订单各页签数量（随搜索条件变化）
     */
    OrderCountVo statusCount(AdminOrderPageQuery query);

    /**
     * 管理端订单详情（含明细）
     */
    OrderVo adminDetail(String orderNo);

    /**
     * 发货：express 快递 / send 送货 / fictitious 虚拟，状态改为待收货
     */
    void send(String orderNo, OrderSendReq req);

    /**
     * 修改运单号 / 送货信息（仅待收货订单）
     */
    void tracking(String orderNo, OrderTrackingReq req);

    /**
     * 商家备注
     */
    void mark(String orderNo, String remark);

    /**
     * 改价（仅未支付且未改价过）
     */
    void price(String orderNo, OrderPriceReq req);

    /**
     * 立即退款：余额退回、账单、库存回滚、订单退款状态置为已退款
     */
    void refund(String orderNo, OrderRefundReq req);

    /**
     * 拒绝退款
     */
    void refundRefuse(String orderNo, OrderRefuseReq req);

    /**
     * 后台删除订单（须用户先删）
     */
    void adminDelete(String orderNo);

    /**
     * 订单操作记录分页
     */
    IPage<OrderLogVo> logs(Page<MallOrderStatus> page, String orderNo);
}