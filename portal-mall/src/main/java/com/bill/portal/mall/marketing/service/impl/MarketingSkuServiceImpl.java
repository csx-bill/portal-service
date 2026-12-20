package com.bill.portal.mall.marketing.service.impl;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.bill.portal.common.core.exception.CheckedException;
import com.bill.portal.mall.marketing.entity.MallMarketingAttr;
import com.bill.portal.mall.marketing.entity.MallMarketingAttrValue;
import com.bill.portal.mall.marketing.mapper.MallMarketingAttrMapper;
import com.bill.portal.mall.marketing.mapper.MallMarketingAttrValueMapper;
import com.bill.portal.mall.marketing.req.MarketingAttrReq;
import com.bill.portal.mall.marketing.req.MarketingSkuReq;
import com.bill.portal.mall.marketing.service.MarketingSkuService;
import com.bill.portal.mall.marketing.vo.MarketingSkuVo;
import com.bill.portal.mall.marketing.vo.MarketingSpecVo;
import com.bill.portal.mall.product.vo.ProductAttrVo;
import com.bill.portal.mall.product.vo.ProductInfoVo;
import com.bill.portal.mall.product.vo.ProductSkuVo;
import com.bill.portal.mall.product.service.IMallProductService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * 营销活动规格助手实现
 * <p>
 * 活动规格存 marketing 自己的表（activity_type + activity_id 归属），不占用商品域规格表；
 * 保存整体删旧插新；详情按 suk 回连主商品规格。
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class MarketingSkuServiceImpl implements MarketingSkuService {

    /** 活动类型：秒杀 */
    public static final int TYPE_SECKILL = 1;
    /** 活动类型：砍价 */
    public static final int TYPE_BARGAIN = 2;
    /** 活动类型：拼团 */
    public static final int TYPE_COMBINATION = 3;

    private final MallMarketingAttrMapper attrMapper;
    private final MallMarketingAttrValueMapper skuMapper;
    private final IMallProductService productService;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public List<MallMarketingAttrValue> saveSkus(Integer activityType, Long activityId,
                                                 List<MarketingAttrReq> attrs, List<MarketingSkuReq> skus) {
        // 整体删旧
        removeSkus(activityType, activityId);
        // 规格名
        for (MarketingAttrReq attr : attrs) {
            MallMarketingAttr row = new MallMarketingAttr();
            row.setActivityType(activityType);
            row.setActivityId(activityId);
            row.setAttrName(attr.getAttrName());
            row.setAttrValues(attr.getAttrValues());
            row.setIsShowImage(attr.getIsShowImage());
            attrMapper.insert(row);
        }
        // SKU
        List<MallMarketingAttrValue> built = new ArrayList<>();
        for (MarketingSkuReq sku : skus) {
            Integer stock = sku.getStock();
            if (stock == null || stock <= 0) {
                throw new CheckedException("商品库存必须大于0");
            }
            Integer quota = sku.getQuota() == null ? stock : sku.getQuota();
            if (quota > stock) {
                throw new CheckedException("限量不能大于库存！");
            }
            MallMarketingAttrValue row = new MallMarketingAttrValue();
            row.setActivityType(activityType);
            row.setActivityId(activityId);
            row.setSuk(sku.getSuk());
            row.setStock(stock);
            row.setSales(0);
            row.setPrice(sku.getPrice());
            row.setImage(sku.getImage());
            row.setCost(sku.getCost());
            row.setBarCode(sku.getBarCode());
            row.setOtPrice(sku.getOtPrice());
            row.setWeight(sku.getWeight());
            row.setVolume(sku.getVolume());
            if (sku.getAttrValue() != null) {
                row.setAttrValue(new LinkedHashMap<>(sku.getAttrValue()));
            }
            row.setVersion(0);
            row.setIsDefault(Boolean.TRUE.equals(sku.getIsDefault()));
            row.setIsShow(sku.getIsShow() == null || sku.getIsShow());
            row.setQuota(quota);
            row.setQuotaShow(quota);
            row.setMinPrice(sku.getMinPrice());
            skuMapper.insert(row);
            built.add(row);
        }
        return built;
    }

    @Override
    public MarketingSpecVo mergeSpec(Integer activityType, Long activityId, Long productId) {
        ProductInfoVo master = productService.info(productId);
        MarketingSpecVo vo = new MarketingSpecVo();
        vo.setProductId(productId);
        vo.setSpecType(master.getSpecType());

        // 规格名：有活动规格用活动的，否则回主商品
        List<MallMarketingAttr> attrRows = attrMapper.selectList(Wrappers.<MallMarketingAttr>lambdaQuery()
                .eq(MallMarketingAttr::getActivityType, activityType)
                .eq(MallMarketingAttr::getActivityId, activityId));
        if (attrRows.isEmpty()) {
            vo.setAttr(master.getAttr());
        } else {
            vo.setAttr(attrRows.stream().map(this::toAttrVo).collect(Collectors.toList()));
        }

        // SKU 合并：主商品逐条回连活动 SKU，剩余活动 SKU（主商品规格已变）追加在后
        List<MallMarketingAttrValue> skuRows = skuMapper.selectList(Wrappers.<MallMarketingAttrValue>lambdaQuery()
                .eq(MallMarketingAttrValue::getActivityType, activityType)
                .eq(MallMarketingAttrValue::getActivityId, activityId)
                .orderByAsc(MallMarketingAttrValue::getId));
        Map<String, MallMarketingAttrValue> bySuk = skuRows.stream()
                .collect(Collectors.toMap(MallMarketingAttrValue::getSuk, Function.identity(), (a, b) -> a, LinkedHashMap::new));

        List<MarketingSkuVo> merged = new ArrayList<>();
        for (ProductSkuVo masterSku : master.getAttrValue()) {
            MarketingSkuVo item = new MarketingSkuVo();
            org.springframework.beans.BeanUtils.copyProperties(masterSku, item);
            MallMarketingAttrValue activitySku = bySuk.remove(masterSku.getSuk());
            if (activitySku != null) {
                applyActivitySku(item, activitySku);
            } else {
                item.setId(null);
                item.setQuota(masterSku.getStock());
            }
            merged.add(item);
        }
        for (MallMarketingAttrValue activitySku : bySuk.values()) {
            MarketingSkuVo item = new MarketingSkuVo();
            item.setSuk(activitySku.getSuk());
            item.setStock(activitySku.getStock());
            item.setPrice(activitySku.getPrice());
            item.setImage(activitySku.getImage());
            item.setCost(activitySku.getCost());
            item.setBarCode(activitySku.getBarCode());
            item.setOtPrice(activitySku.getOtPrice());
            item.setWeight(activitySku.getWeight());
            item.setVolume(activitySku.getVolume());
            item.setAttrValue(activitySku.getAttrValue());
            item.setIsDefault(activitySku.getIsDefault());
            item.setIsShow(activitySku.getIsShow());
            applyActivitySku(item, activitySku);
            merged.add(item);
        }
        vo.setAttrValue(merged);
        return vo;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void removeSkus(Integer activityType, Long activityId) {
        attrMapper.delete(Wrappers.<MallMarketingAttr>lambdaQuery()
                .eq(MallMarketingAttr::getActivityType, activityType)
                .eq(MallMarketingAttr::getActivityId, activityId));
        skuMapper.delete(Wrappers.<MallMarketingAttrValue>lambdaQuery()
                .eq(MallMarketingAttrValue::getActivityType, activityType)
                .eq(MallMarketingAttrValue::getActivityId, activityId));
    }

    private void applyActivitySku(MarketingSkuVo item, MallMarketingAttrValue activitySku) {
        item.setId(activitySku.getId());
        item.setPrice(activitySku.getPrice());
        item.setQuota(activitySku.getQuota());
        item.setQuotaShow(activitySku.getQuotaShow());
        item.setMinPrice(activitySku.getMinPrice());
        if (activitySku.getImage() != null && !activitySku.getImage().isEmpty()) {
            item.setImage(activitySku.getImage());
        }
    }

    private ProductAttrVo toAttrVo(MallMarketingAttr row) {
        ProductAttrVo vo = new ProductAttrVo();
        vo.setAttrName(row.getAttrName());
        vo.setAttrValues(row.getAttrValues());
        vo.setIsShowImage(row.getIsShowImage());
        return vo;
    }
}
