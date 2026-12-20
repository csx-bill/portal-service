package com.bill.portal.mall.marketing.job;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.bill.portal.common.core.tenant.TenantBroker;
import com.bill.portal.mall.marketing.entity.MallCombinationMember;
import com.bill.portal.mall.marketing.entity.MallCombinationTeam;
import com.bill.portal.mall.marketing.mapper.MallCombinationMemberMapper;
import com.bill.portal.mall.marketing.mapper.MallCombinationTeamMapper;
import com.bill.portal.mall.order.entity.MallOrder;
import com.bill.portal.mall.order.mapper.MallOrderMapper;
import com.bill.portal.mall.order.req.OrderRefundReq;
import com.bill.portal.mall.order.service.IMallOrderService;
import com.bill.portal.mall.pay.service.MallWxSubscribeService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 拼团超时自动失败任务：
 * <ul>
 *   <li>到期未成团的团改为失败（条件更新，重复执行不会重复处理）；</li>
 *   <li>已支付成员订单自动原路 / 原余额退款，并回滚拼团库存、优惠券、积分等资源；</li>
 *   <li>单个团 / 单个成员失败不影响其他记录。</li>
 * </ul>
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class MallCombinationAutoJob {

    private final MallCombinationTeamMapper teamMapper;
    private final MallCombinationMemberMapper memberMapper;
    private final MallOrderMapper orderMapper;
    private final IMallOrderService orderService;
    private final MallWxSubscribeService subscribeService;

    @Scheduled(cron = "${mall.combination.job-cron:0 */5 * * * ?}")
    public void execute() {
        LocalDateTime now = LocalDateTime.now();
        LambdaQueryWrapper<MallCombinationTeam> lqw = Wrappers.lambdaQuery();
        lqw.select(MallCombinationTeam::getId, MallCombinationTeam::getCombinationId,
                MallCombinationTeam::getTenantId, MallCombinationTeam::getExpireTime);
        lqw.eq(MallCombinationTeam::getStatus, 0);
        lqw.lt(MallCombinationTeam::getExpireTime, now);
        List<MallCombinationTeam> teams = teamMapper.selectList(lqw);
        if (teams.isEmpty()) {
            return;
        }
        Map<Long, List<MallCombinationTeam>> grouped = new LinkedHashMap<>();
        List<MallCombinationTeam> noTenant = new ArrayList<>();
        for (MallCombinationTeam team : teams) {
            if (team.getTenantId() == null) {
                noTenant.add(team);
            } else {
                grouped.computeIfAbsent(team.getTenantId(), key -> new ArrayList<>()).add(team);
            }
        }
        for (Map.Entry<Long, List<MallCombinationTeam>> entry : grouped.entrySet()) {
            Long tenantId = entry.getKey();
            try {
                TenantBroker.runAs(tenantId, id -> processTeams(entry.getValue(), now));
            } catch (Exception e) {
                log.error("拼团超时任务租户[{}]处理失败", tenantId, e);
            }
        }
        processTeams(noTenant, now);
    }

    private void processTeams(List<MallCombinationTeam> teams, LocalDateTime now) {
        for (MallCombinationTeam team : teams) {
            try {
                failTeam(team, now);
            } catch (Exception e) {
                log.warn("拼团超时处理失败，teamId={}：{}", team.getId(), e.getMessage());
            }
        }
    }

    private void failTeam(MallCombinationTeam team, LocalDateTime now) {
        LambdaUpdateWrapper<MallCombinationTeam> luw = Wrappers.lambdaUpdate();
        luw.set(MallCombinationTeam::getStatus, 2);
        luw.eq(MallCombinationTeam::getId, team.getId());
        luw.eq(MallCombinationTeam::getStatus, 0);
        luw.lt(MallCombinationTeam::getExpireTime, now);
        if (teamMapper.update(null, luw) == 0) {
            return;
        }
        log.info("拼团超时失败：teamId={}", team.getId());
        List<MallCombinationMember> members = memberMapper.selectList(
                Wrappers.<MallCombinationMember>lambdaQuery()
                        .eq(MallCombinationMember::getTeamId, team.getId()));
        for (MallCombinationMember member : members) {
            refundMember(member);
        }
    }

    private void refundMember(MallCombinationMember member) {
        if (member.getOrderId() == null) {
            return;
        }
        MallOrder order = orderMapper.selectById(member.getOrderId());
        if (order == null || !Boolean.TRUE.equals(order.getPaid())) {
            return;
        }
        if (Integer.valueOf(2).equals(order.getRefundStatus())
                || Integer.valueOf(3).equals(order.getRefundStatus())) {
            return;
        }
        BigDecimal amount = order.getPayPrice();
        if (amount == null || amount.signum() <= 0) {
            return;
        }
        try {
            OrderRefundReq req = new OrderRefundReq();
            req.setAmount(amount);
            orderService.refund(order.getOrderNo(), req);
            log.info("拼团失败退款成功：teamId={}, orderNo={}", member.getTeamId(), order.getOrderNo());
            subscribeService.sendGroupResult(member.getUserId(), order.getOrderNo(), false,
                    "拼团未成团，订单款项将原路退回");
        } catch (Exception e) {
            log.warn("拼团失败退款失败：teamId={}, orderNo={}（{}）",
                    member.getTeamId(), order.getOrderNo(), e.getMessage());
        }
    }
}
