package com.bill.portal.mall.marketing.service;

import com.bill.portal.mall.marketing.entity.MallMarketingAttrValue;
import com.bill.portal.mall.marketing.req.MarketingAttrReq;
import com.bill.portal.mall.marketing.req.MarketingSkuReq;
import com.bill.portal.mall.marketing.vo.MarketingSpecVo;

import java.util.List;

/**
 * 营销活动规格助手：秒杀 / 砍价 / 拼团共用的规格校验、保存与「按 suk 合并主商品规格」。
 */
public interface MarketingSkuService {

    /**
     * 校验并整体保存活动的规格名与 SKU（先删旧再插新）
     *
     * @param activityType 活动类型：1 秒杀，2 砍价，3 拼团
     * @param activityId   活动商品ID（对应活动表的 id）
     * @param attrs        规格名列表
     * @param skus         SKU 列表（限量不传按库存计，须不大于库存）
     * @return 保存后的 SKU 实体（含生成的 ID，供活动主体聚合 price / stock / quota）
     */
    List<MallMarketingAttrValue> saveSkus(Integer activityType, Long activityId,
                                          List<MarketingAttrReq> attrs, List<MarketingSkuReq> skus);

    /**
     * 详情用：按 suk 把活动 SKU 合并回主商品规格（活动侧覆盖价格 / 限量，缺失的回主商品值）
     */
    MarketingSpecVo mergeSpec(Integer activityType, Long activityId, Long productId);

    /**
     * 删除活动的规格与 SKU（随活动删除）
     */
    void removeSkus(Integer activityType, Long activityId);
}
