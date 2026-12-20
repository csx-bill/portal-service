package com.bill.portal.mall.product.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.bill.portal.mall.product.entity.MallRegion;
import com.bill.portal.mall.product.vo.RegionTreeVo;

import java.util.List;

/**
 * 省市区字典 Service（树接口）
 */
public interface IMallRegionService extends IService<MallRegion> {

    /**
     * 省市区树（字段 cityId/name/child）
     */
    List<RegionTreeVo> tree();
}
