package com.bill.portal.mall.product.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.bill.portal.mall.product.entity.MallProduct;
import com.bill.portal.mall.product.req.AppProductPageQuery;
import com.bill.portal.mall.product.vo.AppHomeVo;
import com.bill.portal.mall.product.vo.AppProductDetailVo;
import com.bill.portal.mall.product.vo.AppProductVo;
import com.bill.portal.mall.product.vo.CategoryTreeVo;

import java.util.List;

/**
 * 小程序商品浏览 Service（匿名可访问）
 */
public interface IMallAppProductService {

    /**
     * 首页固定布局：分类 + 热卖 / 新品 / 推荐
     */
    AppHomeVo home();

    /**
     * 商品分页：只返回上架商品；父分类自动展开全部下级分类
     */
    IPage<AppProductVo> page(Page<MallProduct> page, AppProductPageQuery query);

    /**
     * 商品详情：只返回上架商品与上架 SKU，剔除管理端字段
     */
    AppProductDetailVo detail(Long id);

    /**
     * 启用分类树
     */
    List<CategoryTreeVo> categories();
}