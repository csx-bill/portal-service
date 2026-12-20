package com.bill.portal.mall.points.job;

import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.bill.portal.common.core.tenant.TenantBroker;
import com.bill.portal.mall.points.entity.MallPointsLog;
import com.bill.portal.mall.points.mapper.MallPointsLogMapper;
import com.bill.portal.mall.user.entity.MallUser;
import com.bill.portal.mall.user.mapper.MallUserMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.support.TransactionTemplate;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 积分过期任务：按积分流水上的 expire_time 逐笔过期扣减。
 * <p>
 * 每条已过期且正向的积分流水只过期一次（写入 type = expire、order_id = 原流水ID 的流水标记）；
 * 用户当前可用积分不足时按可用积分扣减到 0，避免出现负积分。
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class MallPointsExpireJob {

    private final MallPointsLogMapper logMapper;
    private final MallUserMapper userMapper;
    private final TransactionTemplate transactionTemplate;

    @Scheduled(cron = "${mall.points.expire-cron:0 30 1 * * ?}")
    public void execute() {
        LocalDateTime now = LocalDateTime.now();
        List<MallPointsLog> logs = logMapper.selectList(Wrappers.<MallPointsLog>lambdaQuery()
                .select(MallPointsLog::getId, MallPointsLog::getUserId,
                        MallPointsLog::getChangeValue, MallPointsLog::getExpireTime,
                        MallPointsLog::getTenantId)
                .gt(MallPointsLog::getChangeValue, 0)
                .isNotNull(MallPointsLog::getExpireTime)
                .le(MallPointsLog::getExpireTime, now)
                .orderByAsc(MallPointsLog::getId));
        if (logs.isEmpty()) {
            return;
        }
        Map<Long, List<MallPointsLog>> grouped = new LinkedHashMap<>();
        List<MallPointsLog> noTenant = new ArrayList<>();
        for (MallPointsLog log : logs) {
            if (log.getTenantId() == null) {
                noTenant.add(log);
            } else {
                grouped.computeIfAbsent(log.getTenantId(), key -> new ArrayList<>()).add(log);
            }
        }
        for (Map.Entry<Long, List<MallPointsLog>> entry : grouped.entrySet()) {
            Long tenantId = entry.getKey();
            try {
                TenantBroker.runAs(tenantId, id -> processLogs(entry.getValue()));
            } catch (Exception e) {
                log.error("积分过期任务租户[{}]处理失败", tenantId, e);
            }
        }
        processLogs(noTenant);
    }

    private void processLogs(List<MallPointsLog> logs) {
        for (MallPointsLog logItem : logs) {
            try {
                transactionTemplate.executeWithoutResult(status -> expireOne(logItem));
            } catch (Exception e) {
                log.warn("积分过期处理失败，logId={}：{}", logItem.getId(), e.getMessage());
            }
        }
    }

    private void expireOne(MallPointsLog source) {
        long expired = logMapper.selectCount(Wrappers.<MallPointsLog>lambdaQuery()
                .eq(MallPointsLog::getType, "expire")
                .eq(MallPointsLog::getOrderId, source.getId()));
        if (expired > 0) {
            return;
        }
        MallUser user = userMapper.selectById(source.getUserId());
        if (user == null) {
            return;
        }
        int available = user.getIntegral() == null ? 0 : user.getIntegral();
        int sourcePoints = source.getChangeValue() == null ? 0 : source.getChangeValue();
        int deduct = Math.min(available, sourcePoints);
        int balance = available;
        if (deduct > 0) {
            LambdaUpdateWrapper<MallUser> update = Wrappers.lambdaUpdate();
            update.setSql("integral = integral - " + deduct);
            update.eq(MallUser::getId, user.getId());
            update.ge(MallUser::getIntegral, deduct);
            if (userMapper.update(null, update) == 0) {
                return;
            }
            MallUser after = userMapper.selectById(user.getId());
            balance = after == null || after.getIntegral() == null ? 0 : after.getIntegral();
        }
        MallPointsLog expireLog = new MallPointsLog();
        expireLog.setUserId(source.getUserId());
        expireLog.setChangeValue(-deduct);
        expireLog.setBalance(balance);
        expireLog.setType("expire");
        expireLog.setOrderId(source.getId());
        expireLog.setRemark("积分过期扣除（来源流水ID：" + source.getId()
                + "，过期积分" + sourcePoints + "）");
        logMapper.insert(expireLog);
        log.info("积分过期扣减成功：userId={}, 来源流水={}, 扣减={}, 剩余={}",
                source.getUserId(), source.getId(), deduct, balance);
    }
}
