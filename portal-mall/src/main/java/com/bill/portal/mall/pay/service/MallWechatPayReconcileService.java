package com.bill.portal.mall.pay.service;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.bill.portal.mall.order.entity.MallOrder;
import com.bill.portal.mall.order.entity.MallOrderRefund;
import com.bill.portal.mall.order.mapper.MallOrderMapper;
import com.bill.portal.mall.order.mapper.MallOrderRefundMapper;
import com.bill.portal.mall.order.service.IMallOrderAfterSaleService;
import com.bill.portal.mall.order.service.IMallOrderService;
import com.bill.portal.mall.pay.vo.WechatPayConfigVo;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 微信支付 / 退款对账服务：
 * 查询近 24 小时未支付订单的微信交易状态、查询退款中订单的微信退款状态，
 * 补偿回调丢失导致的支付 / 退款状态不一致。
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class MallWechatPayReconcileService {

    private final IMallWechatConfigService wechatConfigService;
    private final MallWechatPayService wechatPayService;
    private final MallOrderMapper orderMapper;
    private final MallOrderRefundMapper orderRefundMapper;
    private final IMallOrderService orderService;
    private final IMallOrderAfterSaleService afterSaleService;

    public ReconcileSummary reconcile() {
        ReconcileSummary summary = new ReconcileSummary();
        summary.setStartedAt(LocalDateTime.now());
        WechatPayConfigVo config = wechatConfigService.getPayConfig();
        if (!Boolean.TRUE.equals(config.getEnabled())) {
            summary.setMessage("微信支付未启用，跳过对账");
            return summary;
        }
        LocalDateTime start = LocalDateTime.now().minusHours(24);
        List<MallOrder> unpaid = orderMapper.selectList(Wrappers.<MallOrder>lambdaQuery()
                .select(MallOrder::getId, MallOrder::getOrderNo, MallOrder::getTenantId)
                .eq(MallOrder::getPaid, false)
                .eq(MallOrder::getIsDel, false)
                .eq(MallOrder::getIsSystemDel, false)
                .ge(MallOrder::getCreateTime, start));
        for (MallOrder order : unpaid) {
            summary.setCheckedOrders(summary.getCheckedOrders() + 1);
            try {
                String state = wechatPayService.queryOrderTradeState(order.getOrderNo());
                if ("SUCCESS".equalsIgnoreCase(state)) {
                    orderService.markWechatPaid(order.getOrderNo(), order.getTenantId(), null);
                    summary.setRecoveredOrders(summary.getRecoveredOrders() + 1);
                    log.info("微信支付对账补单成功：orderNo={}", order.getOrderNo());
                }
            } catch (Exception e) {
                log.debug("微信支付对账查询跳过：orderNo={}, msg={}", order.getOrderNo(), e.getMessage());
            }
        }
        List<MallOrder> refunding = orderMapper.selectList(Wrappers.<MallOrder>lambdaQuery()
                .select(MallOrder::getId, MallOrder::getOrderNo, MallOrder::getTenantId)
                .eq(MallOrder::getPayType, "weixin")
                .eq(MallOrder::getRefundStatus, 3));
        for (MallOrder order : refunding) {
            summary.setCheckedRefunds(summary.getCheckedRefunds() + 1);
            String outRefundNo = "R" + order.getOrderNo();
            try {
                String status = wechatPayService.queryRefundStatus(outRefundNo);
                if ("SUCCESS".equalsIgnoreCase(status)) {
                    orderService.markWechatRefundResult(order.getOrderNo(), outRefundNo,
                            "SUCCESS", order.getTenantId());
                    summary.setRecoveredRefunds(summary.getRecoveredRefunds() + 1);
                    log.info("微信退款对账补单成功：orderNo={}", order.getOrderNo());
                }
            } catch (Exception e) {
                log.debug("微信退款对账查询跳过：orderNo={}, msg={}", order.getOrderNo(), e.getMessage());
            }
        }
        // 售后单退款中对账
        List<MallOrderRefund> afterSales = orderRefundMapper.selectList(
                Wrappers.<MallOrderRefund>lambdaQuery()
                        .select(MallOrderRefund::getId, MallOrderRefund::getRefundNo,
                                MallOrderRefund::getOrderNo)
                        .eq(MallOrderRefund::getStatus, 3));
        for (MallOrderRefund refund : afterSales) {
            summary.setCheckedRefunds(summary.getCheckedRefunds() + 1);
            try {
                String status = wechatPayService.queryRefundStatus(refund.getRefundNo());
                if ("SUCCESS".equalsIgnoreCase(status)) {
                    afterSaleService.handleWechatRefundNotify(refund.getRefundNo(), "SUCCESS");
                    summary.setRecoveredRefunds(summary.getRecoveredRefunds() + 1);
                    log.info("售后退款对账补单成功：refundNo={}", refund.getRefundNo());
                }
            } catch (Exception e) {
                log.debug("售后退款对账查询跳过：refundNo={}, msg={}",
                        refund.getRefundNo(), e.getMessage());
            }
        }
        summary.setFinishedAt(LocalDateTime.now());
        summary.setMessage("对账完成");
        return summary;
    }

    @Data
    public static class ReconcileSummary {
        private LocalDateTime startedAt;
        private LocalDateTime finishedAt;
        private int checkedOrders;
        private int recoveredOrders;
        private int checkedRefunds;
        private int recoveredRefunds;
        private String message;
    }
}
