/**
 * 营销域：优惠券、秒杀、砍价、拼团（积分在 {@code points}，不在本域）。
 *
 * <p>路由前缀 {@code /mall/marketing}；表前缀 {@code mall_coupon_*}、{@code mall_seckill_*}、
 * {@code mall_bargain}、{@code mall_combination}、{@code mall_marketing_attr_*}。
 *
 * <p>活动商品（秒杀 / 砍价 / 拼团）的 SKU 不放进商品域的规格表：商品域的
 * {@code mall_product_attr_value} 只存商品自己的规格，活动侧按
 * {@code mall_marketing_attr_value.activity_type + activity_id} 另存一份，
 * 详情时按 suk 与主商品规格合并（活动价覆盖、缺的回落主商品）。
 *
 * <p>用户参与数据（券的领取记录、砍价参与 / 帮砍、拼团团记录）依赖商城用户模块，
 * 用户模块落地前只做管理端配置；表与页面随用户模块一起补。
 */
package com.bill.portal.mall.marketing;
