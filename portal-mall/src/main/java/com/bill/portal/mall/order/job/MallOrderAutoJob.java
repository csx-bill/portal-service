package com.bill.portal.mall.order.job;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.bill.portal.common.core.tenant.TenantBroker;
import com.bill.portal.mall.order.entity.MallOrder;
import com.bill.portal.mall.order.mapper.MallOrderMapper;
import com.bill.portal.mall.order.service.IMallOrderService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;

/**
 * 订单自动任务：
 * <ul>
 *   <li>未支付订单超过配置时长自动关闭（回滚库存 / 优惠券 / 活动库存）；</li>
 *   <li>已发货订单超过配置天数自动确认收货（待评价，发放积分并冻结佣金）。</li>
 * </ul>
 * 先以无租户上下文查出待处理订单，再按租户切换到对应租户执行，单笔失败不影响其他订单。
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class MallOrderAutoJob {

    private final MallOrderMapper orderMapper;
    private final IMallOrderService orderService;

    @Value("${mall.order.unpaid-timeout-minutes:30}")
    private long unpaidTimeoutMinutes;

    @Value("${mall.order.auto-receive-days:10}")
    private long autoReceiveDays;

    @Scheduled(cron = "${mall.order.job-cron:0 */5 * * * ?}")
    public void execute() {
        closeUnpaidOrders();
        autoReceiveOrders();
    }

    /** 超时未支付：关闭订单并释放占用资源 */
    private void closeUnpaidOrders() {
        LocalDateTime deadline = LocalDateTime.now().minusMinutes(unpaidTimeoutMinutes);
        List<MallOrder> orders = orderMapper.selectList(Wrappers.<MallOrder>lambdaQuery()
                .select(MallOrder::getId, MallOrder::getOrderNo, MallOrder::getUserId,
                        MallOrder::getTenantId)
                .eq(MallOrder::getPaid, false)
                .eq(MallOrder::getRefundStatus, 0)
                .eq(MallOrder::getIsDel, false)
                .eq(MallOrder::getIsSystemDel, false)
                .le(MallOrder::getCreateTime, deadline));
        runByTenant(orders, "超时关闭", order ->
                orderService.cancel(order.getUserId(), order.getOrderNo()));
    }

    /** 发货后自动确认收货 */
    private void autoReceiveOrders() {
        LocalDateTime deadline = LocalDateTime.now().minusDays(autoReceiveDays);
        List<MallOrder> orders = orderMapper.selectList(Wrappers.<MallOrder>lambdaQuery()
                .select(MallOrder::getId, MallOrder::getOrderNo, MallOrder::getUserId,
                        MallOrder::getTenantId)
                .eq(MallOrder::getPaid, true)
                .eq(MallOrder::getStatus, 1)
                .eq(MallOrder::getRefundStatus, 0)
                .eq(MallOrder::getIsDel, false)
                .eq(MallOrder::getIsSystemDel, false)
                .le(MallOrder::getUpdateTime, deadline));
        runByTenant(orders, "自动确认收货", order ->
                orderService.take(order.getUserId(), order.getOrderNo()));
    }

    private void runByTenant(List<MallOrder> orders, String action, Consumer<MallOrder> handler) {
        if (orders.isEmpty()) {
            return;
        }
        Map<Long, List<MallOrder>> grouped = new LinkedHashMap<>();
        List<MallOrder> noTenant = new ArrayList<>();
        for (MallOrder order : orders) {
            if (order.getTenantId() == null) {
                noTenant.add(order);
            } else {
                grouped.computeIfAbsent(order.getTenantId(), key -> new ArrayList<>()).add(order);
            }
        }
        for (Map.Entry<Long, List<MallOrder>> entry : grouped.entrySet()) {
            Long tenantId = entry.getKey();
            try {
                TenantBroker.runAs(tenantId, id -> runOrders(entry.getValue(), action, handler));
            } catch (Exception e) {
                log.error("订单{}任务租户[{}]处理失败", action, tenantId, e);
            }
        }
        runOrders(noTenant, action, handler);
    }

    private void runOrders(List<MallOrder> orders, String action, Consumer<MallOrder> handler) {
        for (MallOrder order : orders) {
            try {
                handler.accept(order);
                log.info("订单{}成功：{}", action, order.getOrderNo());
            } catch (Exception e) {
                log.warn("订单{}失败：{}（{}）", action, order.getOrderNo(), e.getMessage());
            }
        }
    }
}
