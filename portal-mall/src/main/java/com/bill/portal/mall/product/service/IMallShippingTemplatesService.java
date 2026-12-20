package com.bill.portal.mall.product.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.bill.portal.mall.product.entity.MallShippingTemplates;
import com.bill.portal.mall.product.req.FreightReq;
import com.bill.portal.mall.product.req.KeywordsQuery;
import com.bill.portal.mall.product.vo.FreightInfoVo;

/**
 * 运费模板 Service
 */
public interface IMallShippingTemplatesService extends IService<MallShippingTemplates> {

    /**
     * 分页查询，keywords 匹配模板名称，按 sort 倒序、id 倒序
     */
    IPage<MallShippingTemplates> page(Page<MallShippingTemplates> page, KeywordsQuery query);

    /**
     * 模板详情：含区域运费与包邮规则（按 uniqid 分组，title 已加方括号）
     */
    FreightInfoVo info(Long id);

    /**
     * 新增模板，返回模板ID
     */
    Long create(FreightReq req);

    /**
     * 修改模板：区域费用与包邮规则整体覆盖
     */
    void update(Long id, FreightReq req);

    /**
     * 删除模板：有商品使用时拒绝；连同区域费用与包邮规则一并删除
     */
    void delete(Long id);
}
