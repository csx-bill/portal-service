package com.bill.portal.mall.finance.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.bill.portal.common.core.exception.CheckedException;
import com.bill.portal.mall.distribution.entity.MallDistributionProduct;
import com.bill.portal.mall.distribution.entity.MallDistributionSku;
import com.bill.portal.mall.distribution.mapper.MallDistributionProductMapper;
import com.bill.portal.mall.distribution.mapper.MallDistributionSkuMapper;
import com.bill.portal.mall.distribution.service.IMallDistributionService;
import com.bill.portal.mall.distribution.vo.DistributionConfigVo;
import com.bill.portal.mall.finance.entity.MallUserBrokerageRecord;
import com.bill.portal.mall.finance.mapper.MallUserBrokerageRecordMapper;
import com.bill.portal.mall.finance.req.BrokerageRecordQuery;
import com.bill.portal.mall.finance.service.IMallBrokerageService;
import com.bill.portal.mall.finance.vo.BrokerageRecordVo;
import com.bill.portal.mall.order.entity.MallOrder;
import com.bill.portal.mall.order.entity.MallOrderInfo;
import com.bill.portal.mall.order.mapper.MallOrderInfoMapper;
import com.bill.portal.mall.order.mapper.MallOrderMapper;
import com.bill.portal.mall.user.entity.MallUser;
import com.bill.portal.mall.user.mapper.MallUserMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * 佣金流水 Service 实现
 * <p>
 * 支付成功生成两级佣金流水（创建态）；到达分佣节点后进入冻结期；
 * 到期由定时任务或提现/佣金页懒解冻，解冻时增加用户可提现佣金；
 * 订单退款只失效未完成的佣金（与参考一致，已解冻不追回）。
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class MallBrokerageServiceImpl extends ServiceImpl<MallUserBrokerageRecordMapper, MallUserBrokerageRecord>
        implements IMallBrokerageService {

    private static final String LINK_TYPE_ORDER = "order";
    private static final String LINK_TYPE_WITHDRAW = "withdraw";
    private static final String LINK_TYPE_YUE = "yue";

    private static final int TYPE_ADD = 1;
    private static final int TYPE_SUB = 2;

    private static final int STATUS_CREATE = 1;
    private static final int STATUS_FROZEN = 2;
    private static final int STATUS_COMPLETE = 3;
    private static final int STATUS_INVALID = 4;
    private static final int STATUS_WITHDRAW = 5;

    private final MallOrderMapper orderMapper;
    private final MallOrderInfoMapper orderInfoMapper;
    private final MallUserMapper userMapper;
    private final MallDistributionProductMapper distributionProductMapper;
    private final MallDistributionSkuMapper distributionSkuMapper;
    private final IMallDistributionService distributionService;
    private final MallBrokerageThawService thawService;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void generateOnPay(Long orderId) {
        MallOrder order = orderMapper.selectById(orderId);
        if (order == null || !Boolean.TRUE.equals(order.getPaid())) {
            return;
        }
        DistributionConfigVo config = distributionService.getConfig();
        if (!Boolean.TRUE.equals(config.getBrokerageFuncStatus())) {
            return;
        }
        MallUser buyer = userMapper.selectById(order.getUserId());
        if (buyer == null || buyer.getSpreadUid() == null || buyer.getSpreadUid() < 1
                || buyer.getSpreadUid().equals(buyer.getId())) {
            return;
        }
        List<LevelUser> levelUsers = resolveLevelUsers(buyer);
        if (levelUsers.isEmpty()) {
            return;
        }
        List<MallOrderInfo> items = orderInfoMapper.selectList(
                Wrappers.<MallOrderInfo>lambdaQuery().eq(MallOrderInfo::getOrderId, orderId));
        if (items.isEmpty()) {
            return;
        }
        Map<Long, Boolean> productSubMap = loadProductSubMap(items);
        Map<Long, MallDistributionSku> skuMap = loadSkuMap(items);

        List<MallUserBrokerageRecord> records = new ArrayList<>();
        for (LevelUser levelUser : levelUsers) {
            BigDecimal commission = calculateCommission(levelUser.level(), items,
                    productSubMap, skuMap, config);
            if (commission.compareTo(BigDecimal.ZERO) <= 0) {
                continue;
            }
            MallUserBrokerageRecord record = new MallUserBrokerageRecord();
            record.setUserId(levelUser.user().getId());
            record.setLinkId(order.getOrderNo());
            record.setLinkType(LINK_TYPE_ORDER);
            record.setType(TYPE_ADD);
            record.setTitle("订单返佣");
            record.setPrice(commission);
            record.setMark("获得推广佣金，分佣" + commission);
            record.setStatus(STATUS_CREATE);
            record.setFrozenTime(config.getExtractTime() == null ? 0 : config.getExtractTime());
            record.setBrokerageLevel(levelUser.level());
            records.add(record);
        }
        if (records.isEmpty()) {
            return;
        }
        saveBatch(records);
        if ("pay".equals(config.getStoreBrokerageShareNode())) {
            freezeRecords(records, config);
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void freezeByNode(String orderNo, String node) {
        DistributionConfigVo config = distributionService.getConfig();
        if (!Boolean.TRUE.equals(config.getBrokerageFuncStatus())
                || !node.equals(config.getStoreBrokerageShareNode())) {
            return;
        }
        List<MallUserBrokerageRecord> records = list(Wrappers.<MallUserBrokerageRecord>lambdaQuery()
                .eq(MallUserBrokerageRecord::getLinkId, orderNo)
                .eq(MallUserBrokerageRecord::getLinkType, LINK_TYPE_ORDER)
                .eq(MallUserBrokerageRecord::getStatus, STATUS_CREATE));
        if (records.isEmpty()) {
            return;
        }
        freezeRecords(records, config);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void invalidateByOrder(String orderNo) {
        LambdaUpdateWrapper<MallUserBrokerageRecord> luw = Wrappers.lambdaUpdate();
        luw.set(MallUserBrokerageRecord::getStatus, STATUS_INVALID);
        luw.set(MallUserBrokerageRecord::getUpdateTime, LocalDateTime.now());
        luw.eq(MallUserBrokerageRecord::getLinkId, orderNo);
        luw.eq(MallUserBrokerageRecord::getLinkType, LINK_TYPE_ORDER);
        luw.in(MallUserBrokerageRecord::getStatus, STATUS_CREATE, STATUS_FROZEN);
        baseMapper.update(null, luw);
    }

    @Override
    public void thawDueForCurrentTenant() {
        List<MallUserBrokerageRecord> due = list(Wrappers.<MallUserBrokerageRecord>lambdaQuery()
                .eq(MallUserBrokerageRecord::getStatus, STATUS_FROZEN)
                .le(MallUserBrokerageRecord::getThawTime, LocalDateTime.now())
                .orderByAsc(MallUserBrokerageRecord::getId));
        for (MallUserBrokerageRecord record : due) {
            try {
                thawService.thaw(record.getId());
            } catch (Exception e) {
                log.error("佣金解冻失败，recordId={}", record.getId(), e);
            }
        }
    }

    @Override
    public IPage<MallUserBrokerageRecord> userPage(Long userId, Page<MallUserBrokerageRecord> page) {
        return super.page(page, Wrappers.<MallUserBrokerageRecord>lambdaQuery()
                .eq(MallUserBrokerageRecord::getUserId, userId)
                .orderByDesc(MallUserBrokerageRecord::getId));
    }

    @Override
    public IPage<BrokerageRecordVo> page(Page<MallUserBrokerageRecord> page, BrokerageRecordQuery query) {
        List<Long> userIds = resolveUserIds(query);
        if (userIds != null && userIds.isEmpty()) {
            Page<BrokerageRecordVo> empty = new Page<>(page.getCurrent(), page.getSize(), 0);
            empty.setRecords(new ArrayList<>());
            return empty;
        }
        LambdaQueryWrapper<MallUserBrokerageRecord> lqw = Wrappers.lambdaQuery();
        applyTypeFilter(lqw, query.getType());
        if (userIds != null) {
            lqw.in(MallUserBrokerageRecord::getUserId, userIds);
        }
        lqw.orderByDesc(MallUserBrokerageRecord::getUpdateTime)
                .orderByDesc(MallUserBrokerageRecord::getId);
        IPage<MallUserBrokerageRecord> result = baseMapper.selectPage(page, lqw);

        Page<BrokerageRecordVo> voPage = new Page<>(result.getCurrent(), result.getSize(), result.getTotal());
        if (result.getRecords().isEmpty()) {
            voPage.setRecords(new ArrayList<>());
            return voPage;
        }
        List<Long> recordUserIds = result.getRecords().stream()
                .map(MallUserBrokerageRecord::getUserId).distinct().toList();
        Map<Long, MallUser> userMap = userMapper.selectBatchIds(recordUserIds).stream()
                .collect(Collectors.toMap(MallUser::getId, Function.identity()));
        voPage.setRecords(result.getRecords().stream().map(record -> {
            BrokerageRecordVo vo = new BrokerageRecordVo();
            vo.setId(record.getId());
            vo.setUserId(record.getUserId());
            vo.setType(record.getType());
            vo.setPrice(record.getPrice());
            vo.setTitle(record.getTitle());
            vo.setMark(record.getMark());
            vo.setStatus(record.getStatus());
            vo.setUpdateTime(record.getUpdateTime());
            MallUser user = userMap.get(record.getUserId());
            vo.setUserName(user == null ? "-" : user.getNickname());
            if (LINK_TYPE_WITHDRAW.equals(record.getLinkType())
                    && Integer.valueOf(STATUS_COMPLETE).equals(record.getStatus())
                    && Integer.valueOf(TYPE_SUB).equals(record.getType())) {
                vo.setTitle("提现成功");
            }
            return vo;
        }).collect(Collectors.toList()));
        return voPage;
    }

    private void applyTypeFilter(LambdaQueryWrapper<MallUserBrokerageRecord> lqw, Integer type) {
        if (type == null) {
            lqw.in(MallUserBrokerageRecord::getStatus, STATUS_COMPLETE, STATUS_WITHDRAW);
            return;
        }
        switch (type) {
            case 1 -> {
                lqw.eq(MallUserBrokerageRecord::getLinkType, LINK_TYPE_ORDER);
                lqw.eq(MallUserBrokerageRecord::getStatus, STATUS_COMPLETE);
                lqw.eq(MallUserBrokerageRecord::getType, TYPE_ADD);
            }
            case 2 -> {
                lqw.eq(MallUserBrokerageRecord::getLinkType, LINK_TYPE_WITHDRAW);
                lqw.eq(MallUserBrokerageRecord::getStatus, STATUS_WITHDRAW);
                lqw.eq(MallUserBrokerageRecord::getType, TYPE_SUB);
            }
            case 3 -> {
                lqw.eq(MallUserBrokerageRecord::getLinkType, LINK_TYPE_WITHDRAW);
                lqw.eq(MallUserBrokerageRecord::getStatus, STATUS_COMPLETE);
                lqw.eq(MallUserBrokerageRecord::getType, TYPE_ADD);
            }
            case 4 -> {
                lqw.eq(MallUserBrokerageRecord::getLinkType, LINK_TYPE_WITHDRAW);
                lqw.eq(MallUserBrokerageRecord::getStatus, STATUS_COMPLETE);
                lqw.eq(MallUserBrokerageRecord::getType, TYPE_SUB);
            }
            case 5 -> {
                lqw.eq(MallUserBrokerageRecord::getLinkType, LINK_TYPE_YUE);
                lqw.eq(MallUserBrokerageRecord::getStatus, STATUS_COMPLETE);
                lqw.eq(MallUserBrokerageRecord::getType, TYPE_SUB);
            }
            default -> throw new CheckedException("未知的佣金类型");
        }
    }

    private List<LevelUser> resolveLevelUsers(MallUser buyer) {
        List<LevelUser> result = new ArrayList<>();
        MallUser first = userMapper.selectById(buyer.getSpreadUid());
        if (first == null) {
            return result;
        }
        result.add(new LevelUser(1, first));
        if (first.getSpreadUid() == null || first.getSpreadUid() < 1
                || first.getSpreadUid().equals(first.getId())
                || first.getSpreadUid().equals(buyer.getId())) {
            return result;
        }
        MallUser second = userMapper.selectById(first.getSpreadUid());
        if (second != null && !second.getId().equals(buyer.getId())) {
            result.add(new LevelUser(2, second));
        }
        return result;
    }

    private Map<Long, Boolean> loadProductSubMap(List<MallOrderInfo> items) {
        List<Long> productIds = items.stream().map(MallOrderInfo::getProductId)
                .distinct().toList();
        return distributionProductMapper.selectList(
                        Wrappers.<MallDistributionProduct>lambdaQuery()
                                .in(MallDistributionProduct::getProductId, productIds))
                .stream()
                .collect(Collectors.toMap(MallDistributionProduct::getProductId,
                        product -> Boolean.TRUE.equals(product.getIsSub()),
                        (first, second) -> first));
    }

    private Map<Long, MallDistributionSku> loadSkuMap(List<MallOrderInfo> items) {
        List<Long> skuIds = items.stream().map(MallOrderInfo::getSkuId).distinct().toList();
        return distributionSkuMapper.selectList(
                        Wrappers.<MallDistributionSku>lambdaQuery()
                                .in(MallDistributionSku::getSkuId, skuIds))
                .stream()
                .collect(Collectors.toMap(MallDistributionSku::getSkuId, Function.identity(),
                        (first, second) -> first));
    }

    private BigDecimal calculateCommission(int level, List<MallOrderInfo> items,
                                           Map<Long, Boolean> productSubMap,
                                           Map<Long, MallDistributionSku> skuMap,
                                           DistributionConfigVo config) {
        BigDecimal total = BigDecimal.ZERO;
        BigDecimal rate = BigDecimal.valueOf(level == 1
                ? (config.getStoreBrokerageRatio() == null ? 0 : config.getStoreBrokerageRatio())
                : (config.getStoreBrokerageTwo() == null ? 0 : config.getStoreBrokerageTwo()));
        for (MallOrderInfo item : items) {
            int num = item.getPayNum() == null ? 0 : item.getPayNum();
            if (num <= 0) {
                continue;
            }
            BigDecimal unit = BigDecimal.ZERO;
            boolean isSub = Boolean.TRUE.equals(productSubMap.get(item.getProductId()));
            if (isSub) {
                MallDistributionSku sku = skuMap.get(item.getSkuId());
                if (sku != null) {
                    unit = level == 1 ? sku.getBrokerage() : sku.getBrokerageTwo();
                    if (unit == null) {
                        unit = BigDecimal.ZERO;
                    }
                }
            } else if (rate.compareTo(BigDecimal.ZERO) > 0 && item.getPrice() != null) {
                unit = item.getPrice().multiply(rate)
                        .divide(BigDecimal.valueOf(100), 2, RoundingMode.DOWN);
            }
            total = total.add(unit.multiply(BigDecimal.valueOf(num)));
        }
        return total.setScale(2, RoundingMode.DOWN);
    }

    private void freezeRecords(List<MallUserBrokerageRecord> records, DistributionConfigVo config) {
        int days = config.getExtractTime() == null ? 0 : config.getExtractTime();
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime thawTime = days > 0 ? now.plusDays(days) : now.minusSeconds(1);
        for (MallUserBrokerageRecord record : records) {
            LambdaUpdateWrapper<MallUserBrokerageRecord> luw = Wrappers.lambdaUpdate();
            luw.set(MallUserBrokerageRecord::getStatus, STATUS_FROZEN);
            luw.set(MallUserBrokerageRecord::getFrozenTime, days);
            luw.set(MallUserBrokerageRecord::getThawTime, thawTime);
            luw.set(MallUserBrokerageRecord::getUpdateTime, now);
            luw.eq(MallUserBrokerageRecord::getId, record.getId());
            luw.eq(MallUserBrokerageRecord::getStatus, STATUS_CREATE);
            baseMapper.update(null, luw);
        }
    }

    private List<Long> resolveUserIds(BrokerageRecordQuery query) {
        if (!StringUtils.hasText(query.getContent())) {
            return null;
        }
        String searchType = StringUtils.hasText(query.getSearchType())
                ? query.getSearchType() : "all";
        String keyword = query.getContent().trim();
        LambdaQueryWrapper<MallUser> lqw = Wrappers.lambdaQuery();
        lqw.select(MallUser::getId);
        switch (searchType) {
            case "uid" -> {
                try {
                    lqw.eq(MallUser::getId, Long.valueOf(keyword));
                } catch (NumberFormatException e) {
                    throw new CheckedException("用户ID格式有误");
                }
            }
            case "nickname" -> lqw.like(MallUser::getNickname, keyword);
            case "phone" -> lqw.like(MallUser::getPhone, keyword);
            default -> lqw.and(w -> w.like(MallUser::getNickname, keyword)
                    .or().like(MallUser::getPhone, keyword)
                    .or().like(MallUser::getId, keyword));
        }
        return userMapper.selectList(lqw).stream().map(MallUser::getId).toList();
    }

    private record LevelUser(int level, MallUser user) {
    }
}