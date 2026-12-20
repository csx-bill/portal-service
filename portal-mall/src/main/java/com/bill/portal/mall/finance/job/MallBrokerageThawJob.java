package com.bill.portal.mall.finance.job;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.bill.portal.common.core.tenant.TenantBroker;
import com.bill.portal.mall.finance.entity.MallUserBrokerageRecord;
import com.bill.portal.mall.finance.mapper.MallUserBrokerageRecordMapper;
import com.bill.portal.mall.finance.service.IMallBrokerageService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * 佣金到期解冻定时任务（每小时）。
 * <p>
 * 先以无租户上下文查出所有到期流水，再按租户分组切换到对应租户执行解冻。
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class MallBrokerageThawJob {

    private static final int STATUS_FROZEN = 2;

    private final MallUserBrokerageRecordMapper recordMapper;
    private final IMallBrokerageService brokerageService;

    @Scheduled(cron = "0 0 * * * ?")
    public void execute() {
        List<MallUserBrokerageRecord> due = recordMapper.selectList(
                Wrappers.<MallUserBrokerageRecord>lambdaQuery()
                        .select(MallUserBrokerageRecord::getTenantId)
                        .eq(MallUserBrokerageRecord::getStatus, STATUS_FROZEN)
                        .le(MallUserBrokerageRecord::getThawTime, LocalDateTime.now()));
        if (due.isEmpty()) {
            return;
        }
        Set<Long> tenantIds = due.stream().map(MallUserBrokerageRecord::getTenantId)
                .filter(Objects::nonNull).collect(Collectors.toSet());
        boolean hasNullTenant = due.stream().anyMatch(row -> row.getTenantId() == null);
        for (Long tenantId : tenantIds) {
            try {
                TenantBroker.runAs(tenantId, id -> brokerageService.thawDueForCurrentTenant());
            } catch (Exception e) {
                log.error("佣金解冻任务租户[{}]处理失败", tenantId, e);
            }
        }
        if (hasNullTenant) {
            brokerageService.thawDueForCurrentTenant();
        }
    }
}