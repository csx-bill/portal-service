package com.bill.portal.mall.user.service.impl;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.bill.portal.common.core.exception.CheckedException;
import com.bill.portal.mall.user.entity.MallUser;
import com.bill.portal.mall.user.entity.MallUserGrowthLog;
import com.bill.portal.mall.user.entity.MallUserLevel;
import com.bill.portal.mall.user.mapper.MallUserGrowthLogMapper;
import com.bill.portal.mall.user.mapper.MallUserMapper;
import com.bill.portal.mall.user.service.IMallUserGrowthService;
import com.bill.portal.mall.user.service.IMallUserLevelService;
import com.bill.portal.mall.user.vo.UserLevelInfoVo;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * 用户成长值 Service 实现
 * <p>
 * 确认收货按实付金额发放（1 元 = 1 成长值）；退款扣回；等级由成长值动态计算。
 */
@Service
@RequiredArgsConstructor
public class MallUserGrowthServiceImpl extends ServiceImpl<MallUserGrowthLogMapper, MallUserGrowthLog>
        implements IMallUserGrowthService {

    private final MallUserMapper userMapper;
    private final IMallUserLevelService levelService;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void awardForOrder(Long orderId, Long userId, BigDecimal payPrice, Integer orderType) {
        if (Integer.valueOf(1).equals(orderType) || payPrice == null) {
            return;
        }
        long exists = super.count(Wrappers.<MallUserGrowthLog>lambdaQuery()
                .eq(MallUserGrowthLog::getOrderId, orderId)
                .eq(MallUserGrowthLog::getType, "order_reward"));
        if (exists > 0) {
            return;
        }
        int growth = payPrice.setScale(0, RoundingMode.DOWN).intValue();
        if (growth <= 0) {
            return;
        }
        int updated = userMapper.update(null, Wrappers.<MallUser>lambdaUpdate()
                .setSql("growth = growth + " + growth)
                .eq(MallUser::getId, userId));
        if (updated == 0) {
            return;
        }
        MallUser user = userMapper.selectById(userId);
        writeLog(userId, growth, user.getGrowth(), "order_reward", orderId, "确认收货获得成长值");
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deductForRefund(Long orderId) {
        MallUserGrowthLog reward = super.getOne(Wrappers.<MallUserGrowthLog>lambdaQuery()
                .eq(MallUserGrowthLog::getOrderId, orderId)
                .eq(MallUserGrowthLog::getType, "order_reward")
                .last("limit 1"), false);
        if (reward == null) {
            return;
        }
        long deducted = super.count(Wrappers.<MallUserGrowthLog>lambdaQuery()
                .eq(MallUserGrowthLog::getOrderId, orderId)
                .eq(MallUserGrowthLog::getType, "refund_deduct"));
        if (deducted > 0) {
            return;
        }
        int growth = reward.getChangeValue() == null ? 0 : reward.getChangeValue();
        if (growth <= 0) {
            return;
        }
        MallUser user = userMapper.selectById(reward.getUserId());
        if (user == null) {
            return;
        }
        int before = user.getGrowth() == null ? 0 : user.getGrowth();
        int after = Math.max(before - growth, 0);
        userMapper.update(null, Wrappers.<MallUser>lambdaUpdate()
                .set(MallUser::getGrowth, after)
                .eq(MallUser::getId, user.getId()));
        writeLog(user.getId(), -(before - after), after, "refund_deduct", orderId, "退款扣回成长值");
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void adjust(Long userId, int change, String remark) {
        if (change == 0) {
            throw new CheckedException("调整成长值不能为0");
        }
        MallUser user = userMapper.selectById(userId);
        if (user == null) {
            throw new CheckedException("用户不存在");
        }
        int before = user.getGrowth() == null ? 0 : user.getGrowth();
        if (change < 0 && before < -change) {
            throw new CheckedException("成长值不足，无法扣减");
        }
        int after = before + change;
        userMapper.update(null, Wrappers.<MallUser>lambdaUpdate()
                .set(MallUser::getGrowth, after)
                .eq(MallUser::getId, userId));
        writeLog(userId, change, after, "admin", null,
                remark == null || remark.isEmpty() ? "后台调整成长值" : remark);
    }

    @Override
    public UserLevelInfoVo info(Long userId) {
        MallUser user = userMapper.selectById(userId);
        if (user == null) {
            throw new CheckedException("用户不存在");
        }
        int growth = user.getGrowth() == null ? 0 : user.getGrowth();
        MallUserLevel current = levelService.levelForGrowth(growth);
        MallUserLevel next = levelService.nextLevel(growth);
        UserLevelInfoVo vo = new UserLevelInfoVo();
        vo.setGrowth(growth);
        vo.setLevelName(current == null ? "普通会员" : current.getName());
        vo.setLevelDiscount(current == null || current.getDiscount() == null ? 100 : current.getDiscount());
        vo.setLevelBenefits(current == null ? "" : current.getBenefits());
        vo.setNextLevelName(next == null ? "" : next.getName());
        vo.setNextLevelGrowth(next == null || next.getGrowthThreshold() == null ? 0 : next.getGrowthThreshold());
        vo.setNextLevelDiscount(next == null || next.getDiscount() == null ? 0 : next.getDiscount());
        vo.setLevels(levelService.listEnabled());
        return vo;
    }

    @Override
    public IPage<MallUserGrowthLog> logs(Long userId, Page<MallUserGrowthLog> page) {
        return super.page(page, Wrappers.<MallUserGrowthLog>lambdaQuery()
                .eq(MallUserGrowthLog::getUserId, userId)
                .orderByDesc(MallUserGrowthLog::getId));
    }

    private void writeLog(Long userId, int change, int balance, String type,
                          Long orderId, String remark) {
        MallUserGrowthLog log = new MallUserGrowthLog();
        log.setUserId(userId);
        log.setChangeValue(change);
        log.setBalance(balance);
        log.setType(type);
        log.setOrderId(orderId);
        log.setRemark(remark);
        super.save(log);
    }
}
