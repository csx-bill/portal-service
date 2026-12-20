package com.bill.portal.mall.product.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.bill.portal.mall.product.entity.MallProductRule;
import com.bill.portal.mall.product.req.KeywordsQuery;
import com.bill.portal.mall.product.req.ProductRuleReq;

import java.util.List;

/**
 * 商品规格模板 Service
 */
public interface IMallProductRuleService extends IService<MallProductRule> {

    /**
     * 分页查询，keywords 匹配规格名称或规格值，按 id 倒序
     */
    IPage<MallProductRule> page(Page<MallProductRule> page, KeywordsQuery query);

    /**
     * 新增规格模板，名称重复时拒绝，返回模板ID
     */
    Long create(ProductRuleReq req);

    /**
     * 修改规格模板
     */
    void update(ProductRuleReq req);

    /**
     * 批量删除规格模板
     */
    void delete(List<Long> ids);
}
