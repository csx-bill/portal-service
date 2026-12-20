package com.bill.portal.mall.marketing.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.bill.portal.mall.marketing.entity.MallFullReduction;
import com.bill.portal.mall.marketing.req.FullReductionSaveReq;

import java.math.BigDecimal;
import java.util.List;

/**
 * 满减活动 Service
 */
public interface IMallFullReductionService extends IService<MallFullReduction> {

    IPage<MallFullReduction> adminPage(Page<MallFullReduction> page, String name, Boolean status);

    List<MallFullReduction> listActive();

    BigDecimal discountFor(MallFullReduction activity, BigDecimal eligibleAmount);

    Long create(FullReductionSaveReq req);

    void update(Long id, FullReductionSaveReq req);

    void delete(Long id);
}
