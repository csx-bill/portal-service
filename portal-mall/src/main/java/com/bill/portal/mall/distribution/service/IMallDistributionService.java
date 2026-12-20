package com.bill.portal.mall.distribution.service;

import com.bill.portal.mall.distribution.req.DistributionConfigReq;
import com.bill.portal.mall.distribution.req.DistributionProductReq;
import com.bill.portal.mall.distribution.vo.DistributionConfigVo;
import com.bill.portal.mall.distribution.vo.DistributionProductVo;

/**
 * 分销域 Service：分销设置（单行/租户）+ 商品返佣配置（按商品/SKU 关联）。
 */
public interface IMallDistributionService {

    /**
     * 分销设置；还没有保存过时返回参考默认值
     */
    DistributionConfigVo getConfig();

    /**
     * 保存分销设置；一二级返佣比例相加不能超过 100
     */
    void saveConfig(DistributionConfigReq req);

    /**
     * 商品返佣配置：funcStatus 为分销总开关，skus 已按 skuId 与商品当前规格合并（未保存过金额为 0）
     */
    DistributionProductVo getProductSettings(Long productId);

    /**
     * 保存商品返佣配置：产品行 upsert，SKU 金额整体删旧插新
     */
    void saveProductSettings(Long productId, DistributionProductReq req);
}
