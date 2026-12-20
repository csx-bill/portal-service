package com.bill.portal.mall.marketing.job;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.bill.portal.common.core.tenant.TenantBroker;
import com.bill.portal.mall.marketing.entity.MallCouponUser;
import com.bill.portal.mall.marketing.mapper.MallCouponUserMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 优惠券过期清理：把未使用且已超过使用截止时间的用户优惠券状态置为已过期（2）。
 * 查询侧本身已按 end_time 计算过期，本任务用于落库保持一致。
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class MallCouponExpireJob {

    private final MallCouponUserMapper couponUserMapper;

    @Scheduled(cron = "${mall.coupon.expire-cron:0 20 0 * * ?}")
    public void execute() {
        LocalDateTime now = LocalDateTime.now();
        List<MallCouponUser> expired = couponUserMapper.selectList(
                Wrappers.<MallCouponUser>lambdaQuery()
                        .select(MallCouponUser::getId, MallCouponUser::getTenantId)
                        .eq(MallCouponUser::getStatus, 0)
                        .lt(MallCouponUser::getEndTime, now)
                        .last("limit 1000"));
        if (expired.isEmpty()) {
            return;
        }
        Map<Long, List<Long>> grouped = new LinkedHashMap<>();
        List<Long> noTenant = new ArrayList<>();
        for (MallCouponUser item : expired) {
            if (item.getTenantId() == null) {
                noTenant.add(item.getId());
            } else {
                grouped.computeIfAbsent(item.getTenantId(), key -> new ArrayList<>()).add(item.getId());
            }
        }
        for (Map.Entry<Long, List<Long>> entry : grouped.entrySet()) {
            Long tenantId = entry.getKey();
            try {
                TenantBroker.runAs(tenantId, id -> expireIds(entry.getValue()));
            } catch (Exception e) {
                log.error("优惠券过期任务租户[{}]处理失败", tenantId, e);
            }
        }
        expireIds(noTenant);
    }

    private void expireIds(List<Long> ids) {
        if (ids.isEmpty()) {
            return;
        }
        int rows = couponUserMapper.update(null, Wrappers.<MallCouponUser>lambdaUpdate()
                .set(MallCouponUser::getStatus, 2)
                .in(MallCouponUser::getId, ids)
                .eq(MallCouponUser::getStatus, 0));
        if (rows > 0) {
            log.info("优惠券过期清理完成：处理{}张", rows);
        }
    }
}
