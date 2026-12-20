package com.bill.portal.mall.marketing.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.bill.portal.common.core.exception.CheckedException;
import com.bill.portal.mall.marketing.entity.MallMarketingAttrValue;
import com.bill.portal.mall.marketing.entity.MallSeckill;
import com.bill.portal.mall.marketing.entity.MallSeckillTime;
import com.bill.portal.mall.marketing.mapper.MallMarketingAttrValueMapper;
import com.bill.portal.mall.marketing.mapper.MallSeckillMapper;
import com.bill.portal.mall.marketing.req.SeckillPageQuery;
import com.bill.portal.mall.marketing.req.SeckillSaveReq;
import com.bill.portal.mall.marketing.service.IMallSeckillService;
import com.bill.portal.mall.marketing.service.IMallSeckillTimeService;
import com.bill.portal.mall.marketing.service.MarketingSkuService;
import com.bill.portal.mall.marketing.vo.AppSeckillDetailVo;
import com.bill.portal.mall.marketing.vo.AppSeckillSkuVo;
import com.bill.portal.mall.marketing.vo.AppSeckillVo;
import com.bill.portal.mall.marketing.vo.MarketingSpecVo;
import com.bill.portal.mall.marketing.vo.SeckillInfoVo;
import com.bill.portal.mall.marketing.vo.SeckillVo;
import com.bill.portal.mall.product.entity.MallProduct;
import com.bill.portal.mall.product.service.IMallProductService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * 秒杀商品 Service 实现
 * <p>
 * price / cost / ot_price 取规格最低价一行，stock / quota / quotaShow 为规格限量合计；
 * 开启中禁止修改与删除；开启前校验关联主商品存在。
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class MallSeckillServiceImpl extends ServiceImpl<MallSeckillMapper, MallSeckill>
        implements IMallSeckillService {

    private final IMallProductService productService;
    private final IMallSeckillTimeService seckillTimeService;
    private final MarketingSkuService skuService;
    private final MallMarketingAttrValueMapper marketingSkuMapper;

    @Override
    public IPage<SeckillVo> page(Page<MallSeckill> page, SeckillPageQuery query) {
        LambdaQueryWrapper<MallSeckill> lqw = Wrappers.lambdaQuery();
        if (query.getStatus() != null) {
            lqw.eq(MallSeckill::getStatus, query.getStatus());
        }
        if (query.getTimeId() != null) {
            lqw.eq(MallSeckill::getTimeId, query.getTimeId());
        }
        if (StringUtils.hasText(query.getKeywords())) {
            lqw.like(MallSeckill::getTitle, query.getKeywords());
        }
        lqw.orderByDesc(MallSeckill::getId);
        IPage<MallSeckill> result = super.page(page, lqw);

        // 批量取时段信息，拼状态文案
        List<Long> timeIds = result.getRecords().stream().map(MallSeckill::getTimeId)
                .filter(java.util.Objects::nonNull).distinct().toList();
        Map<Long, MallSeckillTime> timeMap = timeIds.isEmpty() ? Map.of()
                : seckillTimeService.listByIds(timeIds).stream()
                        .collect(Collectors.toMap(MallSeckillTime::getId, Function.identity()));
        return result.convert(seckill -> {
            SeckillVo vo = new SeckillVo();
            org.springframework.beans.BeanUtils.copyProperties(seckill, vo);
            MallSeckillTime slot = timeMap.get(seckill.getTimeId());
            if (slot != null) {
                vo.setManagerName(slot.getName());
                vo.setManagerTime(String.format("%02d:00 - %02d:00", slot.getStartTime(), slot.getEndTime()));
            }
            vo.setStatusName(statusName(seckill));
            return vo;
        });
    }

    @Override
    public SeckillInfoVo info(Long id) {
        MallSeckill seckill = super.getById(id);
        if (seckill == null) {
            throw new CheckedException("秒杀商品不存在");
        }
        SeckillInfoVo vo = new SeckillInfoVo();
        vo.setSeckill(seckill);
        MarketingSpecVo spec = skuService.mergeSpec(MarketingSkuServiceImpl.TYPE_SECKILL, id, seckill.getProductId());
        vo.setProductId(spec.getProductId());
        vo.setSpecType(spec.getSpecType());
        vo.setAttr(spec.getAttr());
        vo.setAttrValue(spec.getAttrValue());
        return vo;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long create(SeckillSaveReq req) {
        MallProduct master = requireMaster(req.getProductId());
        checkTitleUnique(req.getTitle(), null);

        MallSeckill seckill = new MallSeckill();
        applyReq(seckill, req, master);
        seckill.setSales(0);
        super.save(seckill);

        List<MallMarketingAttrValue> skus = skuService.saveSkus(
                MarketingSkuServiceImpl.TYPE_SECKILL, seckill.getId(), req.getAttr(), req.getAttrValue());
        applyAggregate(seckill, skus);
        super.updateById(seckill);
        return seckill.getId();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void update(Long id, SeckillSaveReq req) {
        MallSeckill seckill = super.getById(id);
        if (seckill == null) {
            throw new CheckedException("秒杀商品不存在");
        }
        if (seckill.getStatus() == 1) {
            throw new CheckedException("开启中的秒杀商品不能修改");
        }
        MallProduct master = requireMaster(req.getProductId());
        checkTitleUnique(req.getTitle(), id);

        applyReq(seckill, req, master);
        super.updateById(seckill);
        List<MallMarketingAttrValue> skus = skuService.saveSkus(
                MarketingSkuServiceImpl.TYPE_SECKILL, id, req.getAttr(), req.getAttrValue());
        applyAggregate(seckill, skus);
        super.updateById(seckill);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateStatus(Long id, Integer status) {
        MallSeckill seckill = super.getById(id);
        if (seckill == null) {
            throw new CheckedException("秒杀商品不存在");
        }
        if (seckill.getStatus().equals(status)) {
            throw new CheckedException("秒杀状态无需变更");
        }
        if (status == 1) {
            requireMaster(seckill.getProductId());
        }
        MallSeckill update = new MallSeckill();
        update.setId(id);
        update.setStatus(status);
        super.updateById(update);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void delete(Long id) {
        MallSeckill seckill = super.getById(id);
        if (seckill == null) {
            throw new CheckedException("秒杀商品不存在");
        }
        if (seckill.getStatus() == 1) {
            throw new CheckedException("开启中的秒杀商品不能删除");
        }
        super.removeById(id);
        skuService.removeSkus(MarketingSkuServiceImpl.TYPE_SECKILL, id);
    }

    @Override
    public List<AppSeckillVo> appList(int limit) {
        int size = Math.max(1, Math.min(limit, 50));
        LocalDateTime now = LocalDateTime.now();
        LocalDate today = now.toLocalDate();
        List<MallSeckill> list = super.list(Wrappers.<MallSeckill>lambdaQuery()
                .eq(MallSeckill::getStatus, 1)
                .orderByDesc(MallSeckill::getSort)
                .orderByDesc(MallSeckill::getId));
        List<AppSeckillVo> ongoing = new ArrayList<>();
        List<AppSeckillVo> upcoming = new ArrayList<>();
        for (MallSeckill seckill : list) {
            if (seckill.getStartTime() != null
                    && seckill.getStartTime().toLocalDate().isAfter(today)) {
                continue;
            }
            if (seckill.getStopTime() != null
                    && seckill.getStopTime().toLocalDate().isBefore(today)) {
                continue;
            }
            MallSeckillTime slot = seckillTimeService.getById(seckill.getTimeId());
            if (slot == null || !Boolean.TRUE.equals(slot.getStatus())) {
                continue;
            }
            String state = stateOf(seckill, slot, now);
            if ("ended".equals(state)) {
                continue;
            }
            AppSeckillVo vo = buildAppVo(seckill, slot, state, now);
            if ("ongoing".equals(state)) {
                ongoing.add(vo);
            } else {
                upcoming.add(vo);
            }
        }
        List<AppSeckillVo> result = new ArrayList<>(ongoing);
        result.addAll(upcoming);
        return result.size() > size ? result.subList(0, size) : result;
    }

    @Override
    public AppSeckillDetailVo appDetail(Long id) {
        MallSeckill seckill = super.getById(id);
        if (seckill == null || !Integer.valueOf(1).equals(seckill.getStatus())) {
            throw new CheckedException("秒杀活动不存在或已结束");
        }
        MallSeckillTime slot = seckillTimeService.getById(seckill.getTimeId());
        LocalDateTime now = LocalDateTime.now();
        String state = slot == null ? "ended" : stateOf(seckill, slot, now);
        AppSeckillDetailVo vo = new AppSeckillDetailVo();
        vo.setSeckill(buildAppVo(seckill, slot, state, now));
        vo.setContent(seckill.getContent());
        List<MallMarketingAttrValue> skuRows = marketingSkuMapper.selectList(
                Wrappers.<MallMarketingAttrValue>lambdaQuery()
                        .eq(MallMarketingAttrValue::getActivityType, MarketingSkuServiceImpl.TYPE_SECKILL)
                        .eq(MallMarketingAttrValue::getActivityId, id)
                        .eq(MallMarketingAttrValue::getIsShow, true)
                        .orderByAsc(MallMarketingAttrValue::getId));
        List<AppSeckillSkuVo> skus = new ArrayList<>();
        for (MallMarketingAttrValue row : skuRows) {
            AppSeckillSkuVo sku = new AppSeckillSkuVo();
            sku.setId(row.getId());
            sku.setSuk(row.getSuk());
            sku.setPrice(row.getPrice());
            sku.setStock(row.getStock());
            sku.setQuota(row.getQuota());
            sku.setQuotaShow(row.getQuotaShow());
            sku.setSales(row.getSales());
            sku.setImage(row.getImage());
            sku.setAttrValue(row.getAttrValue());
            sku.setIsDefault(row.getIsDefault());
            sku.setIsShow(row.getIsShow());
            skus.add(sku);
        }
        vo.setSkus(skus);
        return vo;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deductStock(Long seckillId, Long seckillSkuId, int num) {
        LambdaUpdateWrapper<MallMarketingAttrValue> skuUpdate = Wrappers.lambdaUpdate();
        skuUpdate.setSql("stock = stock - " + num);
        skuUpdate.setSql("quota = quota - " + num);
        skuUpdate.setSql("sales = sales + " + num);
        skuUpdate.setSql("version = version + 1");
        skuUpdate.eq(MallMarketingAttrValue::getId, seckillSkuId);
        skuUpdate.eq(MallMarketingAttrValue::getActivityType, MarketingSkuServiceImpl.TYPE_SECKILL);
        skuUpdate.eq(MallMarketingAttrValue::getActivityId, seckillId);
        skuUpdate.eq(MallMarketingAttrValue::getIsShow, true);
        skuUpdate.ge(MallMarketingAttrValue::getStock, num);
        skuUpdate.ge(MallMarketingAttrValue::getQuota, num);
        if (marketingSkuMapper.update(null, skuUpdate) == 0) {
            throw new CheckedException("秒杀商品已抢完");
        }

        LambdaUpdateWrapper<MallSeckill> activityUpdate = Wrappers.lambdaUpdate();
        activityUpdate.setSql("stock = stock - " + num);
        activityUpdate.setSql("quota = quota - " + num);
        activityUpdate.setSql("sales = sales + " + num);
        activityUpdate.eq(MallSeckill::getId, seckillId);
        activityUpdate.ge(MallSeckill::getStock, num);
        activityUpdate.ge(MallSeckill::getQuota, num);
        if (!super.update(activityUpdate)) {
            throw new CheckedException("秒杀商品已抢完");
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void returnStock(Long seckillId, Long seckillSkuId, int num) {
        if (seckillId == null || seckillSkuId == null || num <= 0) {
            return;
        }
        LambdaUpdateWrapper<MallMarketingAttrValue> skuUpdate = Wrappers.lambdaUpdate();
        skuUpdate.setSql("stock = stock + " + num);
        skuUpdate.setSql("quota = quota + " + num);
        skuUpdate.setSql("sales = GREATEST(sales - " + num + ", 0)");
        skuUpdate.setSql("version = version + 1");
        skuUpdate.eq(MallMarketingAttrValue::getId, seckillSkuId);
        skuUpdate.eq(MallMarketingAttrValue::getActivityType, MarketingSkuServiceImpl.TYPE_SECKILL);
        skuUpdate.eq(MallMarketingAttrValue::getActivityId, seckillId);
        if (marketingSkuMapper.update(null, skuUpdate) == 0) {
            log.warn("返还秒杀 SKU 库存失败：seckillId={}, skuId={}", seckillId, seckillSkuId);
        }

        LambdaUpdateWrapper<MallSeckill> activityUpdate = Wrappers.lambdaUpdate();
        activityUpdate.setSql("stock = stock + " + num);
        activityUpdate.setSql("quota = quota + " + num);
        activityUpdate.setSql("sales = GREATEST(sales - " + num + ", 0)");
        activityUpdate.eq(MallSeckill::getId, seckillId);
        if (!super.update(activityUpdate)) {
            log.warn("返还秒杀活动库存失败：seckillId={}", seckillId);
        }
    }

    private AppSeckillVo buildAppVo(MallSeckill seckill, MallSeckillTime slot,
                                    String state, LocalDateTime now) {
        AppSeckillVo vo = new AppSeckillVo();
        vo.setId(seckill.getId());
        vo.setProductId(seckill.getProductId());
        vo.setTitle(seckill.getTitle());
        vo.setImage(seckill.getImage());
        vo.setPrice(seckill.getPrice());
        vo.setOtPrice(seckill.getOtPrice());
        vo.setSales(seckill.getSales());
        vo.setStock(seckill.getStock());
        vo.setQuota(seckill.getQuota());
        vo.setQuotaShow(seckill.getQuotaShow());
        int quotaShow = seckill.getQuotaShow() == null ? 0 : seckill.getQuotaShow();
        int sales = seckill.getSales() == null ? 0 : seckill.getSales();
        vo.setProgress(quotaShow <= 0 ? 0 : Math.min(100, sales * 100 / quotaShow));
        vo.setState(state);
        vo.setTimeId(seckill.getTimeId());
        vo.setStartTime(seckill.getStartTime());
        vo.setStopTime(seckill.getStopTime());
        vo.setSpecType(seckill.getSpecType());
        if (slot != null) {
            vo.setSessionName(slot.getName());
            SessionWindow window = sessionWindow(slot, now);
            vo.setSessionStart(window.start());
            vo.setSessionEnd(window.end());
        }
        return vo;
    }

    private String stateOf(MallSeckill seckill, MallSeckillTime slot, LocalDateTime now) {
        if (seckill.getStartTime() != null && now.isBefore(seckill.getStartTime())) {
            return "upcoming";
        }
        if (seckill.getStopTime() != null && now.isAfter(seckill.getStopTime())) {
            return "ended";
        }
        SessionWindow window = sessionWindow(slot, now);
        if (now.isBefore(window.start())) {
            return "upcoming";
        }
        if (!now.isBefore(window.end())) {
            return "ended";
        }
        return "ongoing";
    }

    private SessionWindow sessionWindow(MallSeckillTime slot, LocalDateTime now) {
        int startHour = slot.getStartTime() == null ? 0 : slot.getStartTime();
        int endHour = slot.getEndTime() == null ? 0 : slot.getEndTime();
        LocalDateTime start = now.toLocalDate().atTime(startHour, 0);
        LocalDateTime end = now.toLocalDate().atTime(endHour, 0);
        if (!end.isAfter(start)) {
            end = end.plusDays(1);
        }
        return new SessionWindow(start, end);
    }

    private record SessionWindow(LocalDateTime start, LocalDateTime end) {
    }

    private void applyReq(MallSeckill seckill, SeckillSaveReq req, MallProduct master) {
        seckill.setProductId(req.getProductId());
        seckill.setImage(req.getImage());
        seckill.setImages(req.getImages());
        seckill.setTitle(req.getTitle());
        seckill.setInfo(req.getInfo());
        seckill.setUnitName(req.getUnitName());
        seckill.setSort(req.getSort() == null ? 0 : req.getSort());
        seckill.setStartTime(req.getStartTime());
        seckill.setStopTime(req.getStopTime());
        seckill.setStatus(req.getStatus());
        seckill.setNum(req.getNum());
        seckill.setTimeId(req.getTimeId());
        seckill.setTempId(req.getTempId());
        seckill.setSpecType(req.getSpecType());
        seckill.setContent(req.getContent());
    }

    /** 聚合：最低价一行的 price / otPrice / cost；限量合计作为 stock / quota / quotaShow */
    private void applyAggregate(MallSeckill seckill, List<MallMarketingAttrValue> skus) {
        MallMarketingAttrValue min = skus.stream()
                .min(Comparator.comparing(MallMarketingAttrValue::getPrice))
                .orElseThrow(() -> new CheckedException("请设置商品规格值"));
        seckill.setPrice(min.getPrice());
        seckill.setOtPrice(min.getOtPrice() == null ? masterOtPrice(seckill.getProductId()) : min.getOtPrice());
        seckill.setCost(min.getCost());
        int quotaSum = skus.stream().mapToInt(MallMarketingAttrValue::getQuota).sum();
        seckill.setStock(quotaSum);
        seckill.setQuota(quotaSum);
        seckill.setQuotaShow(quotaSum);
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

    private void checkTitleUnique(String title, Long excludeId) {
        long count = super.count(Wrappers.<MallSeckill>lambdaQuery()
                .eq(MallSeckill::getTitle, title)
                .ne(excludeId != null, MallSeckill::getId, excludeId));
        if (count > 0) {
            throw new CheckedException("秒杀标题已存在");
        }
    }

    /** 活动状态文案：已关闭 / 未开始 / 进行中 / 已结束 */
    private String statusName(MallSeckill seckill) {
        if (seckill.getStatus() == 0) {
            return "已关闭";
        }
        LocalDateTime now = LocalDateTime.now();
        if (seckill.getStartTime() != null && now.isBefore(seckill.getStartTime())) {
            return "未开始";
        }
        if (seckill.getStopTime() != null && now.isAfter(seckill.getStopTime())) {
            return "已结束";
        }
        return "进行中";
    }
}
