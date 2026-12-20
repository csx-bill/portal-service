package com.bill.portal.mall.pay.job;

import com.bill.portal.mall.pay.service.IMallWechatConfigService;
import com.bill.portal.mall.pay.service.MallWechatPayReconcileService;
import com.bill.portal.mall.pay.vo.WechatPayConfigVo;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

/**
 * 微信支付 / 退款定时对账任务
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class MallWechatPayReconcileJob {

    private final IMallWechatConfigService wechatConfigService;
    private final MallWechatPayReconcileService reconcileService;

    @Scheduled(cron = "${mall.wechat.pay.reconcile-cron:0 15 * * * ?}")
    public void execute() {
        WechatPayConfigVo config = wechatConfigService.getPayConfig();
        if (!Boolean.TRUE.equals(config.getEnabled())) {
            return;
        }
        try {
            var summary = reconcileService.reconcile();
            if (summary.getRecoveredOrders() > 0 || summary.getRecoveredRefunds() > 0) {
                log.info("微信支付对账完成：checkedOrders={}, recoveredOrders={}, checkedRefunds={}, recoveredRefunds={}",
                        summary.getCheckedOrders(), summary.getRecoveredOrders(),
                        summary.getCheckedRefunds(), summary.getRecoveredRefunds());
            }
        } catch (Exception e) {
            log.error("微信支付定时对账任务异常", e);
        }
    }
}
