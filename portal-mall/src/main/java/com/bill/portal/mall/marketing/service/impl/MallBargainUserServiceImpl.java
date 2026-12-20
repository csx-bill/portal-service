package com.bill.portal.mall.marketing.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.bill.portal.common.core.exception.CheckedException;
import com.bill.portal.mall.marketing.entity.MallBargain;
import com.bill.portal.mall.marketing.entity.MallBargainHelp;
import com.bill.portal.mall.marketing.entity.MallBargainUser;
import com.bill.portal.mall.marketing.entity.MallMarketingAttrValue;
import com.bill.portal.mall.marketing.mapper.MallBargainHelpMapper;
import com.bill.portal.mall.marketing.mapper.MallBargainUserMapper;
import com.bill.portal.mall.marketing.mapper.MallMarketingAttrValueMapper;
import com.bill.portal.mall.marketing.service.IMallBargainService;
import com.bill.portal.mall.marketing.service.IMallBargainUserService;
import com.bill.portal.mall.marketing.vo.AppBargainDetailVo;
import com.bill.portal.mall.marketing.vo.AppBargainRecordVo;
import com.bill.portal.mall.marketing.vo.AppBargainSkuVo;
import com.bill.portal.mall.marketing.vo.AppBargainVo;
import com.bill.portal.mall.marketing.vo.BargainOrderResult;
import com.bill.portal.mall.user.entity.MallUser;
import com.bill.portal.mall.user.service.IMallUserService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 小程序砍价参与 Service 实现
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class MallBargainUserServiceImpl extends ServiceImpl<MallBargainUserMapper, MallBargainUser>
        implements IMallBargainUserService {

    private final IMallBargainService bargainService;
    private final MallBargainHelpMapper helpMapper;
    private final MallMarketingAttrValueMapper marketingSkuMapper;
    private final IMallUserService userService;

    @Override
    public List<AppBargainVo> appList(int limit) {
        int size = Math.max(1, Math.min(limit, 50));
        LocalDateTime now = LocalDateTime.now();
        List<MallBargain> list = bargainService.list(Wrappers.<MallBargain>lambdaQuery()
                .eq(MallBargain::getStatus, true)
                .orderByDesc(MallBargain::getSort)
                .orderByDesc(MallBargain::getId));
        List<AppBargainVo> result = new ArrayList<>();
        for (MallBargain bargain : list) {
            if (bargain.getStopTime() != null && now.isAfter(bargain.getStopTime())) {
                continue;
            }
            result.add(buildActivity(bargain));
            if (result.size() >= size) {
                break;
            }
        }
        return result;
    }

    @Override
    public AppBargainDetailVo appDetail(Long bargainId, Long userId) {
        MallBargain bargain = bargainService.getById(bargainId);
        if (bargain == null || !Boolean.TRUE.equals(bargain.getStatus())) {
            throw new CheckedException("砍价活动不存在或已结束");
        }
        AppBargainDetailVo vo = new AppBargainDetailVo();
        vo.setBargain(buildActivity(bargain));
        vo.setContent(bargain.getContent());
        vo.setSku(buildSku(findActivitySku(bargainId)));
        if (userId != null) {
            vo.setRecord(myRecord(userId, bargainId));
        }
        return vo;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public AppBargainRecordVo start(Long userId, Long bargainId) {
        MallBargain bargain = bargainService.getById(bargainId);
        requireActive(bargain);
        int stock = bargain.getStock() == null ? 0 : bargain.getStock();
        int quota = bargain.getQuota() == null ? 0 : bargain.getQuota();
        if (stock <= 0 || quota <= 0) {
            throw new CheckedException("砍价商品已抢完");
        }
        int maxTimes = bargain.getNum() == null || bargain.getNum() <= 0 ? 1 : bargain.getNum();
        long count = super.count(Wrappers.<MallBargainUser>lambdaQuery()
                .eq(MallBargainUser::getUserId, userId)
                .eq(MallBargainUser::getBargainId, bargainId));
        if (count >= maxTimes) {
            throw new CheckedException("您已发起过该砍价活动");
        }
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime end = bargain.getStopTime() == null ? now.plusDays(1) : bargain.getStopTime();
        if (!end.isAfter(now)) {
            throw new CheckedException("砍价活动已结束");
        }
        MallBargainUser record = new MallBargainUser();
        record.setBargainId(bargainId);
        record.setUserId(userId);
        record.setStartPrice(bargain.getPrice());
        record.setCurrentPrice(bargain.getPrice());
        record.setMinPrice(bargain.getMinPrice());
        record.setPeopleNum(bargain.getPeopleNum() == null ? 2 : bargain.getPeopleNum());
        record.setHelpCount(0);
        record.setStatus(record.getPeopleNum() <= 0 ? 1 : 0);
        record.setStartTime(now);
        record.setEndTime(end);
        super.save(record);
        return buildRecord(record, bargain, true);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public AppBargainRecordVo help(Long helperUserId, Long recordId) {
        MallBargainUser record = super.getById(recordId);
        if (record == null) {
            throw new CheckedException("砍价记录不存在");
        }
        refreshExpired(record);
        if (!Integer.valueOf(0).equals(record.getStatus())) {
            throw new CheckedException("该砍价已结束");
        }
        if (record.getUserId().equals(helperUserId)) {
            throw new CheckedException("不能帮自己砍价");
        }
        MallBargain bargain = bargainService.getById(record.getBargainId());
        requireActive(bargain);
        long helped = helpMapper.selectCount(Wrappers.<MallBargainHelp>lambdaQuery()
                .eq(MallBargainHelp::getBargainUserId, recordId)
                .eq(MallBargainHelp::getHelperUserId, helperUserId));
        if (helped > 0) {
            throw new CheckedException("您已经帮ta砍过价了");
        }
        int maxHelp = bargain.getBargainNum() == null || bargain.getBargainNum() <= 0
                ? 1 : bargain.getBargainNum();
        long helpedActivity = helpMapper.selectCount(Wrappers.<MallBargainHelp>lambdaQuery()
                .eq(MallBargainHelp::getHelperUserId, helperUserId)
                .eq(MallBargainHelp::getBargainId, record.getBargainId()));
        if (helpedActivity >= maxHelp) {
            throw new CheckedException("您帮砍次数已用完");
        }

        BigDecimal current = record.getCurrentPrice() == null ? BigDecimal.ZERO : record.getCurrentPrice();
        BigDecimal min = record.getMinPrice() == null ? BigDecimal.ZERO : record.getMinPrice();
        int people = record.getPeopleNum() == null || record.getPeopleNum() <= 0 ? 1 : record.getPeopleNum();
        int helpCount = record.getHelpCount() == null ? 0 : record.getHelpCount();
        int steps = people - helpCount;
        BigDecimal remaining = current.subtract(min).max(BigDecimal.ZERO);
        BigDecimal cut;
        if (steps <= 1 || remaining.signum() <= 0) {
            cut = remaining;
        } else {
            cut = remaining.divide(BigDecimal.valueOf(steps), 2, RoundingMode.HALF_UP);
            if (cut.signum() <= 0) {
                cut = remaining;
            }
        }
        if (cut.compareTo(remaining) > 0) {
            cut = remaining;
        }
        int newHelpCount = helpCount + 1;
        BigDecimal newPrice = current.subtract(cut).max(min);
        int newStatus = newHelpCount >= people || newPrice.compareTo(min) <= 0 ? 1 : 0;

        MallBargainHelp help = new MallBargainHelp();
        help.setBargainUserId(recordId);
        help.setBargainId(record.getBargainId());
        help.setHelperUserId(helperUserId);
        help.setCutPrice(cut);
        try {
            helpMapper.insert(help);
        } catch (DuplicateKeyException e) {
            throw new CheckedException("您已经帮ta砍过价了");
        }

        LambdaUpdateWrapper<MallBargainUser> luw = Wrappers.lambdaUpdate();
        luw.set(MallBargainUser::getCurrentPrice, newPrice);
        luw.set(MallBargainUser::getHelpCount, newHelpCount);
        luw.set(MallBargainUser::getStatus, newStatus);
        luw.eq(MallBargainUser::getId, recordId);
        luw.eq(MallBargainUser::getStatus, 0);
        luw.eq(MallBargainUser::getHelpCount, helpCount);
        if (!super.update(luw)) {
            throw new CheckedException("砍价记录已变化，请刷新后重试");
        }
        record.setCurrentPrice(newPrice);
        record.setHelpCount(newHelpCount);
        record.setStatus(newStatus);
        return buildRecord(record, bargain, true);
    }

    @Override
    public AppBargainRecordVo myRecord(Long userId, Long bargainId) {
        MallBargainUser record = super.getOne(Wrappers.<MallBargainUser>lambdaQuery()
                .eq(MallBargainUser::getUserId, userId)
                .eq(MallBargainUser::getBargainId, bargainId)
                .orderByDesc(MallBargainUser::getId)
                .last("limit 1"), false);
        if (record == null) {
            return null;
        }
        refreshExpired(record);
        return buildRecord(record, bargainService.getById(bargainId), true);
    }

    @Override
    public AppBargainRecordVo record(Long userId, Long recordId) {
        MallBargainUser record = super.getById(recordId);
        if (record == null || !record.getUserId().equals(userId)) {
            throw new CheckedException("砍价记录不存在");
        }
        refreshExpired(record);
        return buildRecord(record, bargainService.getById(record.getBargainId()), true);
    }

    @Override
    public AppBargainRecordVo recordForShare(Long recordId) {
        MallBargainUser record = super.getById(recordId);
        if (record == null) {
            throw new CheckedException("砍价记录不存在");
        }
        refreshExpired(record);
        return buildRecord(record, bargainService.getById(record.getBargainId()), true);
    }

    @Override
    public BargainOrderResult validateForOrder(Long userId, Long recordId) {
        MallBargainUser record = super.getById(recordId);
        if (record == null || !record.getUserId().equals(userId)) {
            throw new CheckedException("砍价记录不存在");
        }
        refreshExpired(record);
        if (!Integer.valueOf(1).equals(record.getStatus())) {
            throw new CheckedException("砍价尚未完成");
        }
        if (record.getOrderId() != null) {
            throw new CheckedException("该砍价已下单");
        }
        MallBargain bargain = bargainService.getById(record.getBargainId());
        requireActive(bargain);
        MallMarketingAttrValue sku = findActivitySku(record.getBargainId());
        if (sku == null || !Boolean.TRUE.equals(sku.getIsShow())) {
            throw new CheckedException("砍价商品规格不存在");
        }
        int stock = sku.getStock() == null ? 0 : sku.getStock();
        int quota = sku.getQuota() == null ? stock : sku.getQuota();
        if (stock <= 0 || quota <= 0) {
            throw new CheckedException("砍价商品已抢完");
        }
        BargainOrderResult result = new BargainOrderResult();
        result.setRecordId(record.getId());
        result.setBargainId(record.getBargainId());
        result.setActivitySkuId(sku.getId());
        result.setProductId(bargain.getProductId());
        result.setTitle(bargain.getTitle());
        result.setImage(bargain.getImage());
        result.setTempId(bargain.getTempId());
        result.setPrice(record.getCurrentPrice());
        return result;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void markOrdered(Long recordId, Long orderId) {
        LambdaUpdateWrapper<MallBargainUser> luw = Wrappers.lambdaUpdate();
        luw.set(MallBargainUser::getStatus, 2);
        luw.set(MallBargainUser::getOrderId, orderId);
        luw.eq(MallBargainUser::getId, recordId);
        luw.eq(MallBargainUser::getStatus, 1);
        if (!super.update(luw)) {
            throw new CheckedException("砍价记录已变化，请重新发起");
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void releaseOrder(Long recordId, Long orderId) {
        LambdaUpdateWrapper<MallBargainUser> luw = Wrappers.lambdaUpdate();
        luw.set(MallBargainUser::getStatus, 1);
        luw.set(MallBargainUser::getOrderId, null);
        luw.eq(MallBargainUser::getId, recordId);
        luw.eq(MallBargainUser::getOrderId, orderId);
        luw.eq(MallBargainUser::getStatus, 2);
        super.update(luw);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deductStock(Long bargainId, Long activitySkuId, int num) {
        MallMarketingAttrValue sku = marketingSkuMapper.selectById(activitySkuId);
        if (sku == null) {
            throw new CheckedException("砍价商品规格不存在");
        }
        LambdaUpdateWrapper<MallMarketingAttrValue> skuUpdate = Wrappers.lambdaUpdate();
        skuUpdate.setSql("stock = stock - " + num);
        skuUpdate.setSql("quota = quota - " + num);
        skuUpdate.setSql("sales = sales + " + num);
        skuUpdate.setSql("version = version + 1");
        skuUpdate.eq(MallMarketingAttrValue::getId, activitySkuId);
        skuUpdate.eq(MallMarketingAttrValue::getActivityType, 2);
        skuUpdate.eq(MallMarketingAttrValue::getActivityId, bargainId);
        skuUpdate.ge(MallMarketingAttrValue::getStock, num);
        skuUpdate.ge(MallMarketingAttrValue::getQuota, num);
        if (marketingSkuMapper.update(null, skuUpdate) == 0) {
            throw new CheckedException("砍价商品已抢完");
        }

        LambdaUpdateWrapper<MallBargain> parent = Wrappers.lambdaUpdate();
        parent.setSql("stock = stock - " + num);
        parent.setSql("quota = quota - " + num);
        parent.setSql("sales = sales + " + num);
        parent.eq(MallBargain::getId, bargainId);
        parent.ge(MallBargain::getStock, num);
        parent.ge(MallBargain::getQuota, num);
        if (!bargainService.update(parent)) {
            throw new CheckedException("砍价商品已抢完");
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void returnStock(Long bargainId, Long activitySkuId, int num) {
        if (bargainId == null || activitySkuId == null || num <= 0) {
            return;
        }
        LambdaUpdateWrapper<MallMarketingAttrValue> skuUpdate = Wrappers.lambdaUpdate();
        skuUpdate.setSql("stock = stock + " + num);
        skuUpdate.setSql("quota = quota + " + num);
        skuUpdate.setSql("sales = GREATEST(sales - " + num + ", 0)");
        skuUpdate.setSql("version = version + 1");
        skuUpdate.eq(MallMarketingAttrValue::getId, activitySkuId);
        skuUpdate.eq(MallMarketingAttrValue::getActivityType, 2);
        skuUpdate.eq(MallMarketingAttrValue::getActivityId, bargainId);
        marketingSkuMapper.update(null, skuUpdate);

        LambdaUpdateWrapper<MallBargain> parent = Wrappers.lambdaUpdate();
        parent.setSql("stock = stock + " + num);
        parent.setSql("quota = quota + " + num);
        parent.setSql("sales = GREATEST(sales - " + num + ", 0)");
        parent.eq(MallBargain::getId, bargainId);
        bargainService.update(parent);
    }

    private MallMarketingAttrValue findActivitySku(Long bargainId) {
        return marketingSkuMapper.selectOne(Wrappers.<MallMarketingAttrValue>lambdaQuery()
                .eq(MallMarketingAttrValue::getActivityType, 2)
                .eq(MallMarketingAttrValue::getActivityId, bargainId)
                .orderByAsc(MallMarketingAttrValue::getId)
                .last("limit 1"));
    }

    private AppBargainVo buildActivity(MallBargain bargain) {
        AppBargainVo vo = new AppBargainVo();
        vo.setId(bargain.getId());
        vo.setProductId(bargain.getProductId());
        vo.setTitle(bargain.getTitle());
        vo.setImage(bargain.getImage());
        vo.setStoreName(bargain.getStoreName());
        vo.setPrice(bargain.getPrice());
        vo.setMinPrice(bargain.getMinPrice());
        vo.setStock(bargain.getStock());
        vo.setSales(bargain.getSales());
        vo.setQuota(bargain.getQuota());
        vo.setQuotaShow(bargain.getQuotaShow());
        vo.setPeopleNum(bargain.getPeopleNum());
        vo.setNum(bargain.getNum());
        vo.setBargainNum(bargain.getBargainNum());
        vo.setState(stateOf(bargain));
        vo.setStartTime(bargain.getStartTime());
        vo.setStopTime(bargain.getStopTime());
        return vo;
    }

    private AppBargainSkuVo buildSku(MallMarketingAttrValue sku) {
        if (sku == null) {
            return null;
        }
        AppBargainSkuVo vo = new AppBargainSkuVo();
        vo.setId(sku.getId());
        vo.setSuk(sku.getSuk());
        vo.setPrice(sku.getPrice());
        vo.setStock(sku.getStock());
        vo.setQuota(sku.getQuota());
        vo.setImage(sku.getImage());
        vo.setIsDefault(sku.getIsDefault());
        vo.setIsShow(sku.getIsShow());
        return vo;
    }

    private AppBargainRecordVo buildRecord(MallBargainUser record, MallBargain bargain,
                                           boolean withHelpers) {
        AppBargainRecordVo vo = new AppBargainRecordVo();
        vo.setId(record.getId());
        vo.setUserId(record.getUserId());
        vo.setBargainId(record.getBargainId());
        vo.setStartPrice(record.getStartPrice());
        vo.setCurrentPrice(record.getCurrentPrice());
        vo.setMinPrice(record.getMinPrice());
        vo.setPeopleNum(record.getPeopleNum());
        vo.setHelpCount(record.getHelpCount());
        vo.setStatus(record.getStatus());
        vo.setState(recordState(record));
        vo.setOrderId(record.getOrderId());
        vo.setStartTime(record.getStartTime());
        vo.setEndTime(record.getEndTime());
        if (bargain != null) {
            vo.setTitle(bargain.getTitle());
            vo.setImage(bargain.getImage());
        }
        if (withHelpers) {
            List<MallBargainHelp> helps = helpMapper.selectList(Wrappers.<MallBargainHelp>lambdaQuery()
                    .eq(MallBargainHelp::getBargainUserId, record.getId())
                    .orderByAsc(MallBargainHelp::getCreateTime));
            Map<Long, String> names = helperNames(helps);
            List<AppBargainRecordVo.Helper> helpers = new ArrayList<>();
            for (MallBargainHelp help : helps) {
                AppBargainRecordVo.Helper item = new AppBargainRecordVo.Helper();
                item.setUserId(help.getHelperUserId());
                item.setNickname(names.getOrDefault(help.getHelperUserId(), "好友"));
                item.setCutPrice(help.getCutPrice());
                item.setCreateTime(help.getCreateTime());
                helpers.add(item);
            }
            vo.setHelpers(helpers);
        } else {
            vo.setHelpers(Collections.emptyList());
        }
        return vo;
    }

    private Map<Long, String> helperNames(List<MallBargainHelp> helps) {
        List<Long> ids = helps.stream().map(MallBargainHelp::getHelperUserId).distinct().toList();
        Map<Long, String> map = new HashMap<>();
        if (ids.isEmpty()) {
            return map;
        }
        for (MallUser user : userService.listByIds(ids)) {
            map.put(user.getId(), user.getNickname());
        }
        return map;
    }

    private void refreshExpired(MallBargainUser record) {
        if (Integer.valueOf(0).equals(record.getStatus())
                && record.getEndTime() != null
                && LocalDateTime.now().isAfter(record.getEndTime())) {
            LambdaUpdateWrapper<MallBargainUser> luw = Wrappers.lambdaUpdate();
            luw.set(MallBargainUser::getStatus, 3);
            luw.eq(MallBargainUser::getId, record.getId());
            luw.eq(MallBargainUser::getStatus, 0);
            super.update(luw);
            record.setStatus(3);
        }
    }

    private String recordState(MallBargainUser record) {
        if (Integer.valueOf(1).equals(record.getStatus())) {
            return "success";
        }
        if (Integer.valueOf(2).equals(record.getStatus())) {
            return "ordered";
        }
        if (Integer.valueOf(3).equals(record.getStatus())) {
            return "expired";
        }
        if (record.getEndTime() != null && LocalDateTime.now().isAfter(record.getEndTime())) {
            return "expired";
        }
        return "ongoing";
    }

    private String stateOf(MallBargain bargain) {
        LocalDateTime now = LocalDateTime.now();
        if (bargain.getStartTime() != null && now.isBefore(bargain.getStartTime())) {
            return "upcoming";
        }
        if (bargain.getStopTime() != null && now.isAfter(bargain.getStopTime())) {
            return "ended";
        }
        return "ongoing";
    }

    private void requireActive(MallBargain bargain) {
        if (bargain == null || !Boolean.TRUE.equals(bargain.getStatus())) {
            throw new CheckedException("砍价活动不存在或已结束");
        }
        LocalDateTime now = LocalDateTime.now();
        if (bargain.getStartTime() != null && now.isBefore(bargain.getStartTime())) {
            throw new CheckedException("砍价活动还未开始");
        }
        if (bargain.getStopTime() != null && now.isAfter(bargain.getStopTime())) {
            throw new CheckedException("砍价活动已结束");
        }
    }
}