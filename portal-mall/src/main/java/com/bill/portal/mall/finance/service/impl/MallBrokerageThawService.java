package com.bill.portal.mall.finance.service.impl;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.bill.portal.common.core.exception.CheckedException;
import com.bill.portal.mall.finance.entity.MallUserBrokerageRecord;
import com.bill.portal.mall.finance.mapper.MallUserBrokerageRecordMapper;
import com.bill.portal.mall.user.entity.MallUser;
import com.bill.portal.mall.user.mapper.MallUserMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 单条佣金解冻：流水 2→3，同时增加用户可提现佣金并回写余额快照。
 */
@Service
@RequiredArgsConstructor
public class MallBrokerageThawService {

    private static final int STATUS_FROZEN = 2;
    private static final int STATUS_COMPLETE = 3;

    private final MallUserBrokerageRecordMapper recordMapper;
    private final MallUserMapper userMapper;

    @Transactional(rollbackFor = Exception.class)
    public boolean thaw(Long recordId) {
        MallUserBrokerageRecord record = recordMapper.selectById(recordId);
        if (record == null || !Integer.valueOf(STATUS_FROZEN).equals(record.getStatus())
                || record.getThawTime() == null || record.getThawTime().isAfter(LocalDateTime.now())) {
            return false;
        }
        BigDecimal price = record.getPrice() == null ? BigDecimal.ZERO : record.getPrice();
        int rows = recordMapper.update(null, Wrappers.<MallUserBrokerageRecord>lambdaUpdate()
                .set(MallUserBrokerageRecord::getStatus, STATUS_COMPLETE)
                .set(MallUserBrokerageRecord::getUpdateTime, LocalDateTime.now())
                .eq(MallUserBrokerageRecord::getId, recordId)
                .eq(MallUserBrokerageRecord::getStatus, STATUS_FROZEN));
        if (rows == 0) {
            return false;
        }
        int userRows = userMapper.update(null, Wrappers.<MallUser>lambdaUpdate()
                .setSql("brokerage_price = brokerage_price + " + price.toPlainString())
                .eq(MallUser::getId, record.getUserId()));
        if (userRows == 0) {
            throw new CheckedException("佣金解冻失败：用户不存在");
        }
        MallUser user = userMapper.selectById(record.getUserId());
        recordMapper.update(null, Wrappers.<MallUserBrokerageRecord>lambdaUpdate()
                .set(MallUserBrokerageRecord::getBalance, user.getBrokeragePrice())
                .set(MallUserBrokerageRecord::getUpdateTime, LocalDateTime.now())
                .eq(MallUserBrokerageRecord::getId, recordId));
        return true;
    }
}