/**
 * 商品域：商品、SKU、规格、分类、评论、保障服务、运费模板、省市区字典。
 *
 * <p>路由前缀 {@code /mall/product}；表前缀 {@code mall_product_*}，
 * 另有分类 {@code mall_category}、运费模板 {@code mall_shipping_templates_*}、省市区字典 {@code mall_region}（静态数据，不进租户表）。
 *
 * <p>与开关型模块的边界：分销佣金、积分等是各模块（{@code distribution}、{@code points}）的商品级配置，
 * 本域不为它们建表、不校验、不展示；由各模块自建表按商品 ID / SKU ID 关联，
 * 模块开启时再接入商品编辑页，模块关闭时商品域的接口与页面不受影响。
 * 因此 SKU 的 ID 必须稳定：修改商品时，规格值组合未变的 SKU 原地更新、保留原 ID。
 */
package com.bill.portal.mall.product;
