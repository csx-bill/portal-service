package com.bill.portal.mall.product.service.impl;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.bean.BeanUtil;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.bill.portal.common.core.exception.CheckedException;
import com.bill.portal.mall.product.entity.MallProductRule;
import com.bill.portal.mall.product.mapper.MallProductRuleMapper;
import com.bill.portal.mall.product.req.KeywordsQuery;
import com.bill.portal.mall.product.req.ProductRuleReq;
import com.bill.portal.mall.product.service.IMallProductRuleService;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.List;

/**
 * 商品规格模板 Service 实现
 */
@Service
public class MallProductRuleServiceImpl extends ServiceImpl<MallProductRuleMapper, MallProductRule>
        implements IMallProductRuleService {

    @Override
    public IPage<MallProductRule> page(Page<MallProductRule> page, KeywordsQuery query) {
        return super.page(page, Wrappers.<MallProductRule>lambdaQuery()
                .and(StringUtils.hasText(query.getKeywords()), w -> w
                        .like(MallProductRule::getRuleName, query.getKeywords())
                        .or()
                        .like(MallProductRule::getRuleValue, query.getKeywords()))
                .orderByDesc(MallProductRule::getId));
    }

    @Override
    public Long create(ProductRuleReq req) {
        if (StringUtils.hasText(req.getRuleName())
                && super.count(Wrappers.<MallProductRule>lambdaQuery().eq(MallProductRule::getRuleName, req.getRuleName())) > 0) {
            throw new CheckedException("此规格值已经存在");
        }
        MallProductRule rule = new MallProductRule();
        BeanUtil.copyProperties(req, rule);
        rule.setId(null);
        super.save(rule);
        return rule.getId();
    }

    @Override
    public void update(ProductRuleReq req) {
        if (req.getId() == null) {
            throw new CheckedException("规则id不能为空");
        }
        if (super.getById(req.getId()) == null) {
            throw new CheckedException("规格模板不存在");
        }
        MallProductRule rule = new MallProductRule();
        BeanUtil.copyProperties(req, rule);
        super.updateById(rule);
    }

    @Override
    public void delete(List<Long> ids) {
        if (CollUtil.isEmpty(ids)) {
            return;
        }
        super.removeByIds(ids);
    }
}
