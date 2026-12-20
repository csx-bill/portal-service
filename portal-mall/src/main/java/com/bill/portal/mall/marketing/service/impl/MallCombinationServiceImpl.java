package com.bill.portal.mall.marketing.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.bill.portal.common.core.exception.CheckedException;
import com.bill.portal.mall.marketing.entity.MallCombination;
import com.bill.portal.mall.marketing.entity.MallMarketingAttrValue;
import com.bill.portal.mall.marketing.mapper.MallCombinationMapper;
import com.bill.portal.mall.marketing.req.CombinationPageQuery;
import com.bill.portal.mall.marketing.req.CombinationSaveReq;
import com.bill.portal.mall.marketing.service.IMallCombinationService;
import com.bill.portal.mall.marketing.service.MarketingSkuService;
import com.bill.portal.mall.marketing.vo.CombinationInfoVo;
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
import java.util.Comparator;
import java.util.List;

/**
 * 拼团商品 Service 实现
 * <p>
 * price / ot_price / cost 取规格最低价一行，stock 为规格库存合计、quota / quotaShow 为限量合计；
 * 结束时间必须晚于当前时间；开启中且在活动期内禁止删除（修改不限制，与参考一致）。
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class MallCombinationServiceImpl extends ServiceImpl<MallCombinationMapper, MallCombination>
        implements IMallCombinationService {

    private final IMallProductService productService;
    private final MarketingSkuService skuService;

    @Override
    public IPage<MallCombination> page(Page<MallCombination> page, CombinationPageQuery query) {
        LambdaQueryWrapper<MallCombination> lqw = Wrappers.lambdaQuery();
        if (query.getIsShow() != null) {
            lqw.eq(MallCombination::getIsShow, query.getIsShow());
        }
        if (StringUtils.hasText(query.getKeywords())) {
            lqw.like(MallCombination::getTitle, query.getKeywords());
        }
        lqw.orderByDesc(MallCombination::getId);
        return super.page(page, lqw);
    }

    @Override
    public CombinationInfoVo info(Long id) {
        MallCombination combination = super.getById(id);
        if (combination == null) {
            throw new CheckedException("拼团商品不存在");
        }
        CombinationInfoVo vo = new CombinationInfoVo();
        vo.setCombination(combination);
        MarketingSpecVo spec = skuService.mergeSpec(MarketingSkuServiceImpl.TYPE_COMBINATION, id, combination.getProductId());
        vo.setProductId(spec.getProductId());
        vo.setSpecType(spec.getSpecType());
        vo.setAttr(spec.getAttr());
        vo.setAttrValue(spec.getAttrValue());
        return vo;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long create(CombinationSaveReq req) {
        MallProduct master = requireMaster(req.getProductId());
        checkRules(req);

        MallCombination combination = new MallCombination();
        applyReq(combination, req, master);
        combination.setSales(0);
        super.save(combination);
        applyAggregate(combination, req);
        super.updateById(combination);
        return combination.getId();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void update(Long id, CombinationSaveReq req) {
        MallCombination combination = super.getById(id);
        if (combination == null) {
            throw new CheckedException("拼团商品不存在");
        }
        MallProduct master = requireMaster(req.getProductId());
        checkRules(req);
        applyReq(combination, req, master);
        super.updateById(combination);
        applyAggregate(combination, req);
        super.updateById(combination);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateStatus(Long id, Boolean isShow) {
        MallCombination combination = super.getById(id);
        if (combination == null) {
            throw new CheckedException("拼团商品不存在");
        }
        if (combination.getIsShow().equals(isShow)) {
            throw new CheckedException("拼团状态无需变更");
        }
        MallCombination update = new MallCombination();
        update.setId(id);
        update.setIsShow(isShow);
        super.updateById(update);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void delete(Long id) {
        MallCombination combination = super.getById(id);
        if (combination == null) {
            throw new CheckedException("拼团商品不存在");
        }
        if (Boolean.TRUE.equals(combination.getIsShow()) && isDuringActivity(combination)) {
            throw new CheckedException("活动进行中的拼团商品不能删除");
        }
        super.removeById(id);
        skuService.removeSkus(MarketingSkuServiceImpl.TYPE_COMBINATION, id);
    }

    /** 单规格条数、结束时间、人数 / 数量 / 补齐的边界校验 */
    private void checkRules(CombinationSaveReq req) {
        if (!Boolean.TRUE.equals(req.getSpecType()) && req.getAttrValue().size() > 1) {
            throw new CheckedException("单规格商品只能有一条规格值");
        }
        if (req.getStopTime() != null && !req.getStopTime().isAfter(LocalDateTime.now())) {
            throw new CheckedException("活动结束时间必须晚于当前时间");
        }
        if (req.getVirtualRation() > req.getPeople() - 1) {
            throw new CheckedException("补齐人数不能大于拼团人数减一");
        }
        if (req.getOnceNum() > req.getNum()) {
            throw new CheckedException("单次购买数量不能大于购买数量限制");
        }
    }

    private void applyAggregate(MallCombination combination, CombinationSaveReq req) {
        List<MallMarketingAttrValue> skus = skuService.saveSkus(
                MarketingSkuServiceImpl.TYPE_COMBINATION, combination.getId(), req.getAttr(), req.getAttrValue());
        MallMarketingAttrValue min = skus.stream()
                .min(Comparator.comparing(MallMarketingAttrValue::getPrice))
                .orElseThrow(() -> new CheckedException("请设置商品规格值"));
        combination.setPrice(min.getPrice());
        combination.setOtPrice(min.getOtPrice() == null ? masterOtPrice(combination.getProductId()) : min.getOtPrice());
        combination.setCost(min.getCost());
        int stockSum = skus.stream().mapToInt(MallMarketingAttrValue::getStock).sum();
        int quotaSum = skus.stream().mapToInt(MallMarketingAttrValue::getQuota).sum();
        combination.setStock(stockSum);
        combination.setQuota(quotaSum);
        combination.setQuotaShow(quotaSum);
    }

    private void applyReq(MallCombination combination, CombinationSaveReq req, MallProduct master) {
        combination.setProductId(req.getProductId());
        combination.setImage(req.getImage());
        combination.setImages(req.getImages());
        combination.setTitle(req.getTitle());
        combination.setPeople(req.getPeople());
        combination.setInfo(req.getInfo());
        combination.setUnitName(req.getUnitName());
        combination.setSort(req.getSort() == null ? 0 : req.getSort());
        combination.setIsShow(req.getIsShow());
        combination.setStartTime(req.getStartTime());
        combination.setStopTime(req.getStopTime());
        combination.setEffectiveTime(req.getEffectiveTime());
        combination.setTempId(req.getTempId());
        combination.setNum(req.getNum());
        combination.setOnceNum(req.getOnceNum());
        combination.setVirtualRation(req.getVirtualRation());
        combination.setSpecType(req.getSpecType());
        combination.setContent(req.getContent());
    }

    private boolean isDuringActivity(MallCombination combination) {
        LocalDateTime now = LocalDateTime.now();
        return (combination.getStartTime() == null || !now.isBefore(combination.getStartTime()))
                && (combination.getStopTime() == null || !now.isAfter(combination.getStopTime()));
    }

    private BigDecimal masterOtPrice(Long productId) {
        MallProduct master = productService.getById(productId);
        return master == null ? BigDecimal.ZERO : master.getOtPrice();
    }

    private MallProduct requireMaster(Long productId) {
        MallProduct master = productService.getById(productId);
        if (master == null) {
            throw new CheckedException("关联的商品不存在");
        }
        return master;
    }
}
