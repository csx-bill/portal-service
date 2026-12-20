package com.bill.portal.mall.marketing.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.bill.portal.common.core.exception.CheckedException;
import com.bill.portal.mall.marketing.entity.MallBargain;
import com.bill.portal.mall.marketing.entity.MallMarketingAttrValue;
import com.bill.portal.mall.marketing.mapper.MallBargainMapper;
import com.bill.portal.mall.marketing.req.BargainPageQuery;
import com.bill.portal.mall.marketing.req.BargainSaveReq;
import com.bill.portal.mall.marketing.service.IMallBargainService;
import com.bill.portal.mall.marketing.service.MarketingSkuService;
import com.bill.portal.mall.marketing.vo.BargainInfoVo;
import com.bill.portal.mall.marketing.vo.MarketingSpecVo;
import com.bill.portal.mall.product.entity.MallProduct;
import com.bill.portal.mall.product.service.IMallProductService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 砍价商品 Service 实现（单规格活动）
 * <p>
 * price / minPrice / cost / stock / quota 取所选那条 SKU；须满足 起始金额 - 最低价 ≥ peopleNum × 0.01；
 * 活动进行中（开启且在时间段内）禁止修改与删除。
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class MallBargainServiceImpl extends ServiceImpl<MallBargainMapper, MallBargain>
        implements IMallBargainService {

    private final IMallProductService productService;
    private final MarketingSkuService skuService;

    @Override
    public IPage<MallBargain> page(Page<MallBargain> page, BargainPageQuery query) {
        LambdaQueryWrapper<MallBargain> lqw = Wrappers.lambdaQuery();
        if (query.getStatus() != null) {
            lqw.eq(MallBargain::getStatus, query.getStatus());
        }
        if (StringUtils.hasText(query.getKeywords())) {
            lqw.and(w -> w.like(MallBargain::getTitle, query.getKeywords())
                    .or().like(MallBargain::getStoreName, query.getKeywords()));
        }
        lqw.orderByDesc(MallBargain::getId);
        return super.page(page, lqw);
    }

    @Override
    public BargainInfoVo info(Long id) {
        MallBargain bargain = super.getById(id);
        if (bargain == null) {
            throw new CheckedException("砍价商品不存在");
        }
        BargainInfoVo vo = new BargainInfoVo();
        vo.setBargain(bargain);
        MarketingSpecVo spec = skuService.mergeSpec(MarketingSkuServiceImpl.TYPE_BARGAIN, id, bargain.getProductId());
        vo.setProductId(spec.getProductId());
        vo.setSpecType(spec.getSpecType());
        vo.setAttr(spec.getAttr());
        vo.setAttrValue(spec.getAttrValue());
        return vo;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long create(BargainSaveReq req) {
        MallProduct master = requireMaster(req.getProductId());
        MallBargain bargain = new MallBargain();
        applyReq(bargain, req, master);
        bargain.setSales(0);
        super.save(bargain);
        saveSkus(bargain, req);
        super.updateById(bargain);
        return bargain.getId();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void update(Long id, BargainSaveReq req) {
        MallBargain bargain = super.getById(id);
        if (bargain == null) {
            throw new CheckedException("砍价商品不存在");
        }
        if (isActive(bargain)) {
            throw new CheckedException("活动进行中的砍价商品不能修改");
        }
        MallProduct master = requireMaster(req.getProductId());
        applyReq(bargain, req, master);
        super.updateById(bargain);
        saveSkus(bargain, req);
        super.updateById(bargain);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateStatus(Long id, Boolean status) {
        MallBargain bargain = super.getById(id);
        if (bargain == null) {
            throw new CheckedException("砍价商品不存在");
        }
        if (bargain.getStatus().equals(status)) {
            throw new CheckedException("砍价状态无需变更");
        }
        if (Boolean.TRUE.equals(status)) {
            requireMaster(bargain.getProductId());
        }
        MallBargain update = new MallBargain();
        update.setId(id);
        update.setStatus(status);
        super.updateById(update);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void delete(Long id) {
        MallBargain bargain = super.getById(id);
        if (bargain == null) {
            throw new CheckedException("砍价商品不存在");
        }
        if (isActive(bargain)) {
            throw new CheckedException("活动进行中的砍价商品不能删除");
        }
        super.removeById(id);
        skuService.removeSkus(MarketingSkuServiceImpl.TYPE_BARGAIN, id);
    }

    private void saveSkus(MallBargain bargain, BargainSaveReq req) {
        // 砍价为单规格活动：只能一条 SKU
        if (req.getAttrValue().size() != 1) {
            throw new CheckedException("砍价活动只能选择一个规格");
        }
        List<MallMarketingAttrValue> skus = skuService.saveSkus(
                MarketingSkuServiceImpl.TYPE_BARGAIN, bargain.getId(), req.getAttr(), req.getAttrValue());
        MallMarketingAttrValue sku = skus.get(0);
        bargain.setPrice(sku.getPrice());
        bargain.setMinPrice(sku.getMinPrice() == null ? BigDecimal.ZERO : sku.getMinPrice());
        bargain.setCost(sku.getCost());
        bargain.setStock(sku.getQuota());
        bargain.setQuota(sku.getQuota());
        bargain.setQuotaShow(sku.getQuota());
        // 每人至少砍 1 分：起始金额 - 最低价 ≥ 人数 × 0.01
        BigDecimal floor = bargain.getMinPrice()
                .add(new BigDecimal(req.getPeopleNum()).multiply(new BigDecimal("0.01")));
        if (bargain.getPrice().subtract(bargain.getMinPrice()).compareTo(
                new BigDecimal(req.getPeopleNum()).multiply(new BigDecimal("0.01"))) < 0) {
            throw new CheckedException("砍价起始金额不能小于" + floor.stripTrailingZeros().toPlainString() + "！");
        }
    }

    private void applyReq(MallBargain bargain, BargainSaveReq req, MallProduct master) {
        bargain.setProductId(req.getProductId());
        bargain.setTitle(req.getTitle());
        bargain.setImage(req.getImage());
        bargain.setImages(req.getImages());
        bargain.setStoreName(StringUtils.hasText(req.getStoreName()) ? req.getStoreName() : master.getStoreName());
        bargain.setUnitName(req.getUnitName());
        bargain.setNum(req.getNum());
        bargain.setBargainNum(req.getBargainNum());
        bargain.setPeopleNum(req.getPeopleNum());
        bargain.setStatus(req.getStatus());
        bargain.setInfo(req.getInfo());
        bargain.setSort(req.getSort() == null ? 0 : req.getSort());
        bargain.setTempId(req.getTempId());
        bargain.setStartTime(req.getStartTime());
        bargain.setStopTime(req.getStopTime());
        bargain.setContent(req.getContent());
    }

    /** 活动进行中：开启且当前时间在活动期内 */
    private boolean isActive(MallBargain bargain) {
        if (!Boolean.TRUE.equals(bargain.getStatus())) {
            return false;
        }
        LocalDateTime now = LocalDateTime.now();
        return (bargain.getStartTime() == null || !now.isBefore(bargain.getStartTime()))
                && (bargain.getStopTime() == null || !now.isAfter(bargain.getStopTime()));
    }

    private MallProduct requireMaster(Long productId) {
        MallProduct master = productService.getById(productId);
        if (master == null) {
            throw new CheckedException("关联的商品不存在");
        }
        return master;
    }
}
