package com.bill.portal.mall.user.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.bill.portal.common.core.exception.CheckedException;
import com.bill.portal.mall.user.entity.MallUserLevel;
import com.bill.portal.mall.user.mapper.MallUserLevelMapper;
import com.bill.portal.mall.user.req.UserLevelSaveReq;
import com.bill.portal.mall.user.service.IMallUserLevelService;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.util.List;

/**
 * 会员等级规则 Service 实现
 */
@Service
public class MallUserLevelServiceImpl extends ServiceImpl<MallUserLevelMapper, MallUserLevel>
        implements IMallUserLevelService {

    @Override
    public IPage<MallUserLevel> adminPage(Page<MallUserLevel> page, String name, Boolean status) {
        LambdaQueryWrapper<MallUserLevel> lqw = Wrappers.lambdaQuery();
        lqw.like(StringUtils.hasText(name), MallUserLevel::getName, name);
        lqw.eq(status != null, MallUserLevel::getStatus, status);
        lqw.orderByAsc(MallUserLevel::getGrowthThreshold).orderByDesc(MallUserLevel::getSort);
        return super.page(page, lqw);
    }

    @Override
    public List<MallUserLevel> listEnabled() {
        return super.list(Wrappers.<MallUserLevel>lambdaQuery()
                .eq(MallUserLevel::getStatus, true)
                .orderByAsc(MallUserLevel::getGrowthThreshold)
                .orderByDesc(MallUserLevel::getSort));
    }

    @Override
    public MallUserLevel levelForGrowth(int growth) {
        MallUserLevel current = null;
        for (MallUserLevel level : listEnabled()) {
            int threshold = level.getGrowthThreshold() == null ? 0 : level.getGrowthThreshold();
            if (threshold <= growth) {
                current = level;
            } else {
                break;
            }
        }
        return current;
    }

    @Override
    public MallUserLevel nextLevel(int growth) {
        for (MallUserLevel level : listEnabled()) {
            int threshold = level.getGrowthThreshold() == null ? 0 : level.getGrowthThreshold();
            if (threshold > growth) {
                return level;
            }
        }
        return null;
    }

    @Override
    public Long create(UserLevelSaveReq req) {
        checkNameUnique(req.getName(), null);
        MallUserLevel level = new MallUserLevel();
        apply(level, req);
        super.save(level);
        return level.getId();
    }

    @Override
    public void update(Long id, UserLevelSaveReq req) {
        MallUserLevel level = super.getById(id);
        if (level == null) {
            throw new CheckedException("会员等级不存在");
        }
        checkNameUnique(req.getName(), id);
        apply(level, req);
        super.updateById(level);
    }

    @Override
    public void delete(Long id) {
        MallUserLevel level = super.getById(id);
        if (level == null) {
            throw new CheckedException("会员等级不存在");
        }
        super.removeById(id);
    }

    private void apply(MallUserLevel level, UserLevelSaveReq req) {
        level.setName(req.getName().trim());
        level.setGrowthThreshold(req.getGrowthThreshold() == null ? 0 : req.getGrowthThreshold());
        level.setDiscount(req.getDiscount() == null ? 100 : req.getDiscount());
        level.setPointsRate(req.getPointsRate() == null ? BigDecimal.ONE : req.getPointsRate());
        level.setBenefits(req.getBenefits() == null ? "" : req.getBenefits().trim());
        level.setSort(req.getSort() == null ? 0 : req.getSort());
        level.setStatus(req.getStatus() == null || Boolean.TRUE.equals(req.getStatus()));
    }

    private void checkNameUnique(String name, Long excludeId) {
        long count = super.count(Wrappers.<MallUserLevel>lambdaQuery()
                .eq(MallUserLevel::getName, name.trim())
                .ne(excludeId != null, MallUserLevel::getId, excludeId));
        if (count > 0) {
            throw new CheckedException("等级名称已存在");
        }
    }
}
