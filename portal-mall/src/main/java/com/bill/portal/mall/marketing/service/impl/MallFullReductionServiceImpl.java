package com.bill.portal.mall.marketing.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.bill.portal.common.core.exception.CheckedException;
import com.bill.portal.mall.marketing.dto.FullReductionRule;
import com.bill.portal.mall.marketing.entity.MallFullReduction;
import com.bill.portal.mall.marketing.mapper.MallFullReductionMapper;
import com.bill.portal.mall.marketing.req.FullReductionSaveReq;
import com.bill.portal.mall.marketing.service.IMallFullReductionService;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

/**
 * 满减活动 Service 实现
 */
@Service
public class MallFullReductionServiceImpl extends ServiceImpl<MallFullReductionMapper, MallFullReduction>
        implements IMallFullReductionService {

    private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    @Override
    public IPage<MallFullReduction> adminPage(Page<MallFullReduction> page, String name, Boolean status) {
        LambdaQueryWrapper<MallFullReduction> lqw = Wrappers.lambdaQuery();
        lqw.like(StringUtils.hasText(name), MallFullReduction::getName, name);
        lqw.eq(status != null, MallFullReduction::getStatus, status);
        lqw.orderByDesc(MallFullReduction::getSort).orderByDesc(MallFullReduction::getId);
        return super.page(page, lqw);
    }

    @Override
    public List<MallFullReduction> listActive() {
        LocalDateTime now = LocalDateTime.now();
        return super.list(Wrappers.<MallFullReduction>lambdaQuery()
                .eq(MallFullReduction::getStatus, true)
                .and(w -> w.isNull(MallFullReduction::getStartTime)
                        .or().le(MallFullReduction::getStartTime, now))
                .and(w -> w.isNull(MallFullReduction::getEndTime)
                        .or().ge(MallFullReduction::getEndTime, now))
                .orderByDesc(MallFullReduction::getSort)
                .orderByDesc(MallFullReduction::getId));
    }

    @Override
    public BigDecimal discountFor(MallFullReduction activity, BigDecimal eligibleAmount) {
        if (activity == null || eligibleAmount == null || eligibleAmount.signum() <= 0) {
            return BigDecimal.ZERO;
        }
        List<FullReductionRule> rules = activity.getRules();
        if (rules == null || rules.isEmpty()) {
            return BigDecimal.ZERO;
        }
        BigDecimal best = BigDecimal.ZERO;
        for (FullReductionRule rule : rules) {
            if (rule == null || rule.getThreshold() == null || rule.getDiscount() == null) {
                continue;
            }
            if (eligibleAmount.compareTo(rule.getThreshold()) >= 0
                    && rule.getDiscount().compareTo(best) > 0) {
                best = rule.getDiscount();
            }
        }
        if (best.compareTo(eligibleAmount) > 0) {
            best = eligibleAmount;
        }
        return best.max(BigDecimal.ZERO);
    }

    @Override
    public Long create(FullReductionSaveReq req) {
        MallFullReduction activity = new MallFullReduction();
        apply(activity, req);
        super.save(activity);
        return activity.getId();
    }

    @Override
    public void update(Long id, FullReductionSaveReq req) {
        MallFullReduction activity = super.getById(id);
        if (activity == null) {
            throw new CheckedException("满减活动不存在");
        }
        apply(activity, req);
        super.updateById(activity);
    }

    @Override
    public void delete(Long id) {
        MallFullReduction activity = super.getById(id);
        if (activity == null) {
            throw new CheckedException("满减活动不存在");
        }
        super.removeById(id);
    }

    private void apply(MallFullReduction activity, FullReductionSaveReq req) {
        activity.setName(req.getName().trim());
        int scopeType = req.getScopeType() == null ? 1 : req.getScopeType();
        if (scopeType < 1 || scopeType > 3) {
            throw new CheckedException("适用范围不正确");
        }
        activity.setScopeType(scopeType);
        activity.setScopeIds(req.getScopeIds() == null ? "" : req.getScopeIds().trim());
        if (req.getRules() == null || req.getRules().isEmpty()) {
            throw new CheckedException("请至少配置一条阶梯规则");
        }
        for (FullReductionRule rule : req.getRules()) {
            if (rule == null || rule.getThreshold() == null || rule.getDiscount() == null
                    || rule.getThreshold().signum() <= 0 || rule.getDiscount().signum() <= 0) {
                throw new CheckedException("阶梯规则门槛和减免金额必须大于0");
            }
        }
        activity.setRules(req.getRules());
        activity.setStartTime(parseTime(req.getStartTime()));
        activity.setEndTime(parseTime(req.getEndTime()));
        if (activity.getStartTime() != null && activity.getEndTime() != null
                && activity.getEndTime().isBefore(activity.getStartTime())) {
            throw new CheckedException("结束时间不能早于开始时间");
        }
        activity.setStatus(req.getStatus() == null || Boolean.TRUE.equals(req.getStatus()));
        activity.setSort(req.getSort() == null ? 0 : req.getSort());
    }

    private LocalDateTime parseTime(String value) {
        if (!StringUtils.hasText(value)) {
            return null;
        }
        String text = value.trim();
        try {
            return LocalDateTime.parse(text, FORMATTER);
        } catch (Exception e) {
            try {
                return LocalDateTime.parse(text);
            } catch (Exception ex) {
                throw new CheckedException("时间格式应为 yyyy-MM-dd HH:mm:ss");
            }
        }
    }
}
