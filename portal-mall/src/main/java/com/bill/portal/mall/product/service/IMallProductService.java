package com.bill.portal.mall.product.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.bill.portal.mall.product.entity.MallProduct;
import com.bill.portal.mall.product.req.ProductPageQuery;
import com.bill.portal.mall.product.req.ProductSaveReq;
import com.bill.portal.mall.product.req.ProductStockReq;
import com.bill.portal.mall.product.req.ProductTabCountQuery;
import com.bill.portal.mall.product.vo.ProductInfoVo;
import com.bill.portal.mall.product.vo.ProductTabCountVo;
import com.bill.portal.mall.product.vo.ProductVo;

import java.util.List;

/**
 * 商品 Service
 */
public interface IMallProductService extends IService<MallProduct> {

    /**
     * 商品管理列表（按页签类型过滤），行数据附规格、SKU、详情与分类名
     */
    IPage<ProductVo> page(Page<MallProduct> page, ProductPageQuery query);

    /**
     * 商品管理页签数量：出售中 / 仓库中 / 已售罄 / 警戒库存
     */
    List<ProductTabCountVo> tabCount(ProductTabCountQuery query);

    /**
     * 商品详情（编辑页回填）：规格带规格值，SKU 带属性数组，附详情与保障服务
     */
    ProductInfoVo info(Long id);

    /**
     * 新增商品（默认未上架），返回商品ID
     */
    Long create(ProductSaveReq req);

    /**
     * 修改商品：规格、规格值整体重建，带 id 的 SKU 原地更新以保留订单引用
     */
    void update(ProductSaveReq req);

    /**
     * 删除商品（逻辑删除，删除后不再出现在任何页签）
     */
    void delete(Long id);

    /**
     * 上架
     */
    void onSale(Long id);

    /**
     * 下架
     */
    void offSale(Long id);

    /**
     * 快捷添加库存：商品与各 SKU 库存累加，SKU 按 version 做并发控制
     */
    void addStock(ProductStockReq req);

    /**
     * 是否有商品使用指定运费模板
     */
    boolean isUseShippingTemplate(Long templateId);
}
