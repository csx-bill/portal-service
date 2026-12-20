package com.bill.portal.mall.distribution.service.impl;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.bill.portal.common.core.exception.CheckedException;
import com.bill.portal.mall.distribution.entity.MallDistributionConfig;
import com.bill.portal.mall.distribution.entity.MallDistributionProduct;
import com.bill.portal.mall.distribution.entity.MallDistributionSku;
import com.bill.portal.mall.distribution.mapper.MallDistributionConfigMapper;
import com.bill.portal.mall.distribution.mapper.MallDistributionProductMapper;
import com.bill.portal.mall.distribution.mapper.MallDistributionSkuMapper;
import com.bill.portal.mall.distribution.req.DistributionConfigReq;
import com.bill.portal.mall.distribution.req.DistributionProductReq;
import com.bill.portal.mall.distribution.service.IMallDistributionService;
import com.bill.portal.mall.distribution.vo.DistributionConfigVo;
import com.bill.portal.mall.distribution.vo.DistributionProductVo;
import com.bill.portal.mall.product.entity.MallProduct;
import com.bill.portal.mall.product.service.IMallProductService;
import com.bill.portal.mall.product.vo.ProductInfoVo;
import com.bill.portal.mall.product.vo.ProductSkuVo;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * 分销域 Service 实现
 * <p>
 * 设置为单行/租户（无行时返回参考默认值，保存 upsert）；
 * 商品返佣按商品/SKU 关联存本域表，商品域不携带分销字段；
 * 商品编辑页的分销页签由 funcStatus 决定是否出现。
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class MallDistributionServiceImpl implements IMallDistributionService {

    private final MallDistributionConfigMapper configMapper;
    private final MallDistributionProductMapper productMapper;
    private final MallDistributionSkuMapper skuMapper;
    private final IMallProductService productService;

    @Override
    public DistributionConfigVo getConfig() {
        MallDistributionConfig row = configMapper.selectOne(
                Wrappers.<MallDistributionConfig>lambdaQuery().last("limit 1"), false);
        return toVo(row);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void saveConfig(DistributionConfigReq req) {
        if (req.getStoreBrokerageRatio() + req.getStoreBrokerageTwo() > 100) {
            throw new CheckedException("返佣比例相加不能超过100%");
        }
        MallDistributionConfig row = configMapper.selectOne(
                Wrappers.<MallDistributionConfig>lambdaQuery().last("limit 1"), false);
        if (row == null) {
            row = new MallDistributionConfig();
        }
        row.setBrokerageFuncStatus(req.getBrokerageFuncStatus());
        row.setStoreBrokerageQuota(req.getStoreBrokerageQuota());
        row.setStoreBrokerageRatio(req.getStoreBrokerageRatio());
        row.setStoreBrokerageTwo(req.getStoreBrokerageTwo());
        row.setBrokerageBindind(req.getBrokerageBindind());
        row.setStoreBrokerageIsBubble(req.getStoreBrokerageIsBubble());
        row.setUserExtractMinPrice(req.getUserExtractMinPrice());
        row.setUserExtractBank(req.getUserExtractBank());
        row.setExtractTime(req.getExtractTime());
        row.setStoreBrokerageShareNode(req.getStoreBrokerageShareNode());
        if (row.getId() == null) {
            configMapper.insert(row);
        } else {
            configMapper.updateById(row);
        }
    }

    @Override
    public DistributionProductVo getProductSettings(Long productId) {
        DistributionProductVo vo = new DistributionProductVo();
        vo.setFuncStatus(Boolean.TRUE.equals(getConfig().getBrokerageFuncStatus()));
        vo.setIsSub(false);

        MallDistributionProduct row = productMapper.selectOne(
                Wrappers.<MallDistributionProduct>lambdaQuery()
                        .eq(MallDistributionProduct::getProductId, productId)
                        .last("limit 1"), false);
        if (row != null) {
            vo.setIsSub(Boolean.TRUE.equals(row.getIsSub()));
        }

        // 与商品当前规格合并（按 skuId 回连保存过的金额），未保存过的规格金额为 0
        Map<Long, MallDistributionSku> savedBySkuId = skuMapper.selectList(
                        Wrappers.<MallDistributionSku>lambdaQuery()
                                .eq(MallDistributionSku::getProductId, productId)).stream()
                .collect(Collectors.toMap(MallDistributionSku::getSkuId, Function.identity(), (a, b) -> a));
        ProductInfoVo master = productService.info(productId);
        vo.setSkus(master.getAttrValue().stream()
                .map(sku -> toSkuVo(sku, savedBySkuId.get(sku.getId())))
                .collect(Collectors.toList()));
        return vo;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void saveProductSettings(Long productId, DistributionProductReq req) {
        MallProduct master = productService.getById(productId);
        if (master == null) {
            throw new CheckedException("关联的商品不存在");
        }
        // 单独分佣时金额不能为负（请求注解已保证 ≥0），SKU 必须属于该商品
        List<DistributionProductReq.DistributionSkuReq> skus = req.getSkus() == null
                ? List.of() : req.getSkus();
        if (!skus.isEmpty()) {
            Set<Long> masterSkuIds = productService.info(productId).getAttrValue().stream()
                    .map(ProductSkuVo::getId)
                    .collect(Collectors.toSet());
            for (DistributionProductReq.DistributionSkuReq sku : skus) {
                if (!masterSkuIds.contains(sku.getSkuId())) {
                    throw new CheckedException("SKU 与商品规格不一致");
                }
            }
        }

        MallDistributionProduct row = productMapper.selectOne(
                Wrappers.<MallDistributionProduct>lambdaQuery()
                        .eq(MallDistributionProduct::getProductId, productId)
                        .last("limit 1"), false);
        if (row == null) {
            row = new MallDistributionProduct();
            row.setProductId(productId);
            row.setIsSub(Boolean.TRUE.equals(req.getIsSub()));
            productMapper.insert(row);
        } else {
            row.setIsSub(Boolean.TRUE.equals(req.getIsSub()));
            productMapper.updateById(row);
        }

        // SKU 金额整体删旧插新
        skuMapper.delete(Wrappers.<MallDistributionSku>lambdaQuery()
                .eq(MallDistributionSku::getProductId, productId));
        for (DistributionProductReq.DistributionSkuReq sku : skus) {
            MallDistributionSku row2 = new MallDistributionSku();
            row2.setProductId(productId);
            row2.setSkuId(sku.getSkuId());
            row2.setSuk(sku.getSuk());
            row2.setBrokerage(sku.getBrokerage());
            row2.setBrokerageTwo(sku.getBrokerageTwo());
            skuMapper.insert(row2);
        }
    }

    /** 参考默认值：启用、一级 10%、二级 5%、最低提现 3.5 元、四家银行、冻结 2 天、满 10 元自动开通、气泡开、所有用户、收货后 */
    private DistributionConfigVo toVo(MallDistributionConfig row) {
        DistributionConfigVo vo = new DistributionConfigVo();
        if (row == null) {
            vo.setBrokerageFuncStatus(true);
            vo.setStoreBrokerageQuota(10);
            vo.setStoreBrokerageRatio(10);
            vo.setStoreBrokerageTwo(5);
            vo.setBrokerageBindind(false);
            vo.setStoreBrokerageIsBubble(true);
            vo.setUserExtractMinPrice(new BigDecimal("3.5"));
            vo.setUserExtractBank("中国银行\n建设银行\n农业银行\n工商银行");
            vo.setExtractTime(2);
            vo.setStoreBrokerageShareNode("receipt");
            return vo;
        }
        vo.setBrokerageFuncStatus(Boolean.TRUE.equals(row.getBrokerageFuncStatus()));
        vo.setStoreBrokerageQuota(row.getStoreBrokerageQuota() == null ? 10 : row.getStoreBrokerageQuota());
        vo.setStoreBrokerageRatio(row.getStoreBrokerageRatio() == null ? 10 : row.getStoreBrokerageRatio());
        vo.setStoreBrokerageTwo(row.getStoreBrokerageTwo() == null ? 5 : row.getStoreBrokerageTwo());
        vo.setBrokerageBindind(Boolean.TRUE.equals(row.getBrokerageBindind()));
        vo.setStoreBrokerageIsBubble(row.getStoreBrokerageIsBubble() == null || row.getStoreBrokerageIsBubble());
        vo.setUserExtractMinPrice(row.getUserExtractMinPrice() == null
                ? new BigDecimal("3.5") : row.getUserExtractMinPrice());
        vo.setUserExtractBank(row.getUserExtractBank() == null || row.getUserExtractBank().isEmpty()
                ? "中国银行\n建设银行\n农业银行\n工商银行" : row.getUserExtractBank());
        vo.setExtractTime(row.getExtractTime() == null ? 2 : row.getExtractTime());
        vo.setStoreBrokerageShareNode(row.getStoreBrokerageShareNode() == null
                ? "receipt" : row.getStoreBrokerageShareNode());
        return vo;
    }

    private DistributionProductVo.DistributionSkuVo toSkuVo(ProductSkuVo master, MallDistributionSku saved) {
        DistributionProductVo.DistributionSkuVo vo = new DistributionProductVo.DistributionSkuVo();
        vo.setSkuId(master.getId());
        vo.setSuk(master.getSuk());
        vo.setBrokerage(saved == null ? BigDecimal.ZERO : saved.getBrokerage());
        vo.setBrokerageTwo(saved == null ? BigDecimal.ZERO : saved.getBrokerageTwo());
        return vo;
    }
}
