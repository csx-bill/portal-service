package com.bill.portal.mall.product.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.bill.portal.mall.product.entity.MallBrand;
import com.bill.portal.mall.product.req.BrandSaveReq;

import java.util.List;

/**
 * 商品品牌 Service
 */
public interface IMallBrandService extends IService<MallBrand> {

    IPage<MallBrand> adminPage(Page<MallBrand> page, String name, Boolean status);

    List<MallBrand> listAll();

    Long create(BrandSaveReq req);

    void update(Long id, BrandSaveReq req);

    void delete(Long id);
}
