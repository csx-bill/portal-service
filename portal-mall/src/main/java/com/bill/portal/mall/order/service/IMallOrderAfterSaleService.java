package com.bill.portal.mall.order.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.bill.portal.mall.order.entity.MallOrderRefund;
import com.bill.portal.mall.order.req.OrderRefundApplyReq;
import com.bill.portal.mall.order.vo.OrderRefundVo;

import java.util.List;

/**
 * 订单售后单 Service（支持同一订单多次部分退款）
 */
public interface IMallOrderAfterSaleService {

    OrderRefundVo userCreate(Long userId, String orderNo, OrderRefundApplyReq req);

    List<OrderRefundVo> userList(Long userId, String orderNo);

    void userSubmitReturn(Long userId, Long refundId, String deliveryName, String deliveryId);

    void userCancel(Long userId, Long refundId);

    IPage<OrderRefundVo> adminPage(Page<MallOrderRefund> page, String refundNo, String orderNo, Integer status);

    OrderRefundVo adminDetail(Long id);

    void adminAgreeReturn(Long id);

    void adminReject(Long id, String remark);

    void adminRefund(Long id, String remark);

    /** 微信退款回调 / 对账更新售后单状态 */
    void handleWechatRefundNotify(String refundNo, String refundStatus);
}
