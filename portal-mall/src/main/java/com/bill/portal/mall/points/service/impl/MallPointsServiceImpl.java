package com.bill.portal.mall.points.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.bill.portal.common.core.exception.CheckedException;
import com.bill.portal.mall.points.entity.MallPointsGoods;
import com.bill.portal.mall.points.entity.MallPointsLog;
import com.bill.portal.mall.points.entity.MallPointsRecord;
import com.bill.portal.mall.points.entity.MallPointsRule;
import com.bill.portal.mall.points.entity.MallUserSign;
import com.bill.portal.mall.points.mapper.MallPointsGoodsMapper;
import com.bill.portal.mall.points.mapper.MallPointsLogMapper;
import com.bill.portal.mall.points.mapper.MallPointsRecordMapper;
import com.bill.portal.mall.points.mapper.MallPointsRuleMapper;
import com.bill.portal.mall.points.mapper.MallUserSignMapper;
import com.bill.portal.mall.points.req.PointsGoodsSaveReq;
import com.bill.portal.mall.points.req.PointsRuleSaveReq;
import com.bill.portal.mall.points.service.IMallPointsService;
import com.bill.portal.mall.points.vo.AppPointsGoodsVo;
import com.bill.portal.mall.points.vo.AppPointsHomeVo;
import com.bill.portal.mall.points.vo.PointsExchangeResult;
import com.bill.portal.mall.points.vo.PointsLogVo;
import com.bill.portal.mall.points.vo.PointsRecordVo;
import com.bill.portal.mall.points.vo.PointsRuleVo;
import com.bill.portal.mall.points.vo.PointsSignVo;
import com.bill.portal.mall.points.vo.PointsSummaryVo;
import com.bill.portal.mall.product.entity.MallProduct;
import com.bill.portal.mall.product.entity.MallProductAttrValue;
import com.bill.portal.mall.product.service.IMallProductAttrValueService;
import com.bill.portal.mall.product.service.IMallProductService;
import com.bill.portal.mall.user.entity.MallUser;
import com.bill.portal.mall.user.entity.MallUserLevel;
import com.bill.portal.mall.user.mapper.MallUserMapper;
import com.bill.portal.mall.user.service.IMallUserLevelService;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * 积分商城 Service 实现
 */
@Service
@RequiredArgsConstructor
public class MallPointsServiceImpl extends ServiceImpl<MallPointsGoodsMapper, MallPointsGoods>
        implements IMallPointsService {

    private final MallPointsRuleMapper ruleMapper;
    private final MallPointsLogMapper logMapper;
    private final MallPointsRecordMapper recordMapper;
    private final MallUserSignMapper userSignMapper;
    private final MallUserMapper userMapper;
    private final IMallUserLevelService levelService;
    private final IMallProductService productService;
    private final IMallProductAttrValueService attrValueService;

    @Override
    public PointsRuleVo rule() {
        return toRuleVo(requireRule());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void saveRule(PointsRuleSaveReq req) {
        if (Boolean.TRUE.equals(req.getExchangeEnabled())
                && !Boolean.TRUE.equals(req.getEarnEnabled())) {
            throw new CheckedException("开启积分商城前请先开启购物送积分");
        }
        MallPointsRule rule = findRule();
        boolean isNew = rule == null;
        if (isNew) {
            rule = new MallPointsRule();
        }
        rule.setEarnEnabled(req.getEarnEnabled());
        rule.setEarnRate(req.getEarnRate() == null ? BigDecimal.ONE : req.getEarnRate());
        rule.setExpiryDays(req.getExpiryDays() == null ? 365 : req.getExpiryDays());
        rule.setExchangeEnabled(req.getExchangeEnabled());
        rule.setCashEnabled(req.getCashEnabled());
        rule.setShippingFee(req.getShippingFee() == null ? BigDecimal.ZERO : req.getShippingFee());
        rule.setDailyLimit(req.getDailyLimit() == null ? 0 : req.getDailyLimit());
        rule.setSignEnabled(Boolean.TRUE.equals(req.getSignEnabled()));
        rule.setSignDailyPoints(req.getSignDailyPoints() == null ? 5 : req.getSignDailyPoints());
        rule.setDeductEnabled(Boolean.TRUE.equals(req.getDeductEnabled()));
        rule.setDeductRate(req.getDeductRate() == null || req.getDeductRate() <= 0
                ? 100 : req.getDeductRate());
        int maxPercent = req.getDeductMaxPercent() == null ? 50 : req.getDeductMaxPercent();
        rule.setDeductMaxPercent(Math.max(0, Math.min(100, maxPercent)));
        if (isNew) {
            ruleMapper.insert(rule);
        } else {
            ruleMapper.updateById(rule);
        }
    }

    @Override
    public AppPointsHomeVo home() {
        MallPointsRule rule = requireRule();
        AppPointsHomeVo vo = new AppPointsHomeVo();
        vo.setRule(toRuleVo(rule));
        List<AppPointsGoodsVo> goods = new ArrayList<>();
        if (Boolean.TRUE.equals(rule.getExchangeEnabled())) {
            LocalDateTime now = LocalDateTime.now();
            List<MallPointsGoods> list = super.list(Wrappers.<MallPointsGoods>lambdaQuery()
                    .eq(MallPointsGoods::getStatus, true)
                    .gt(MallPointsGoods::getStock, 0)
                    .and(w -> w.isNull(MallPointsGoods::getStartTime)
                            .or().le(MallPointsGoods::getStartTime, now))
                    .and(w -> w.isNull(MallPointsGoods::getEndTime)
                            .or().ge(MallPointsGoods::getEndTime, now))
                    .orderByDesc(MallPointsGoods::getSort)
                    .orderByDesc(MallPointsGoods::getId));
            for (MallPointsGoods item : list) {
                goods.add(toGoodsVo(item));
            }
        }
        vo.setGoods(goods);
        return vo;
    }

    @Override
    public AppPointsGoodsVo goodsDetail(Long id) {
        MallPointsGoods goods = super.getById(id);
        if (goods == null || !Boolean.TRUE.equals(goods.getStatus())) {
            throw new CheckedException("兑换商品不存在或已下架");
        }
        return toGoodsVo(goods);
    }

    @Override
    public PointsSummaryVo summary(Long userId) {
        MallUser user = userMapper.selectById(userId);
        if (user == null) {
            throw new CheckedException("用户不存在");
        }
        PointsSummaryVo vo = new PointsSummaryVo();
        vo.setIntegral(user.getIntegral() == null ? 0 : user.getIntegral());
        vo.setRule(toRuleVo(requireRule()));
        return vo;
    }

    @Override
    public List<PointsLogVo> logs(Long userId) {
        List<MallPointsLog> list = logMapper.selectList(Wrappers.<MallPointsLog>lambdaQuery()
                .eq(MallPointsLog::getUserId, userId)
                .orderByDesc(MallPointsLog::getId)
                .last("limit 100"));
        List<PointsLogVo> result = new ArrayList<>();
        for (MallPointsLog item : list) {
            PointsLogVo vo = new PointsLogVo();
            vo.setId(item.getId());
            vo.setChangeValue(item.getChangeValue());
            vo.setBalance(item.getBalance());
            vo.setType(item.getType());
            vo.setOrderId(item.getOrderId());
            vo.setExpireTime(item.getExpireTime());
            vo.setRemark(item.getRemark());
            vo.setCreateTime(item.getCreateTime());
            result.add(vo);
        }
        return result;
    }

    @Override
    public PointsSignVo signInfo(Long userId) {
        return buildSignVo(userId, requireRule(), LocalDate.now());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public PointsSignVo sign(Long userId) {
        MallPointsRule rule = requireRule();
        if (!Boolean.TRUE.equals(rule.getSignEnabled())) {
            throw new CheckedException("签到功能未开启");
        }
        LocalDate today = LocalDate.now();
        long exists = userSignMapper.selectCount(Wrappers.<MallUserSign>lambdaQuery()
                .eq(MallUserSign::getUserId, userId)
                .eq(MallUserSign::getSignDate, today));
        if (exists > 0) {
            throw new CheckedException("今日已签到");
        }
        MallUserSign yesterday = userSignMapper.selectOne(Wrappers.<MallUserSign>lambdaQuery()
                .eq(MallUserSign::getUserId, userId)
                .eq(MallUserSign::getSignDate, today.minusDays(1))
                .last("limit 1"), false);
        int continuous = yesterday == null
                ? 1
                : (yesterday.getContinuousDays() == null ? 0 : yesterday.getContinuousDays()) + 1;
        int reward = rule.getSignDailyPoints() == null ? 0 : Math.max(rule.getSignDailyPoints(), 0);
        MallUserSign row = new MallUserSign();
        row.setUserId(userId);
        row.setSignDate(today);
        row.setContinuousDays(continuous);
        row.setRewardPoints(reward);
        try {
            userSignMapper.insert(row);
        } catch (DuplicateKeyException e) {
            throw new CheckedException("今日已签到");
        }
        if (reward > 0) {
            LambdaUpdateWrapper<MallUser> update = Wrappers.lambdaUpdate();
            update.setSql("integral = integral + " + reward);
            update.eq(MallUser::getId, userId);
            if (userMapper.update(null, update) == 0) {
                throw new CheckedException("用户不存在");
            }
            MallUser user = userMapper.selectById(userId);
            writeLog(userId, reward, user.getIntegral(), "sign", null, "每日签到");
        }
        return buildSignVo(userId, rule, today);
    }

    private PointsSignVo buildSignVo(Long userId, MallPointsRule rule, LocalDate today) {
        List<MallUserSign> rows = userSignMapper.selectList(Wrappers.<MallUserSign>lambdaQuery()
                .eq(MallUserSign::getUserId, userId)
                .ge(MallUserSign::getSignDate, today.minusDays(400)));
        Set<LocalDate> allDates = new HashSet<>();
        YearMonth month = YearMonth.from(today);
        List<String> monthSigned = new ArrayList<>();
        DateTimeFormatter formatter = DateTimeFormatter.ISO_LOCAL_DATE;
        for (MallUserSign row : rows) {
            LocalDate date = row.getSignDate();
            if (date == null) {
                continue;
            }
            allDates.add(date);
            if (YearMonth.from(date).equals(month)) {
                monthSigned.add(date.format(formatter));
            }
        }
        boolean signedToday = allDates.contains(today);
        int continuous = 0;
        LocalDate cursor = signedToday ? today : today.minusDays(1);
        while (allDates.contains(cursor)) {
            continuous++;
            cursor = cursor.minusDays(1);
        }
        PointsSignVo vo = new PointsSignVo();
        vo.setEnabled(Boolean.TRUE.equals(rule.getSignEnabled()));
        vo.setSignedToday(signedToday);
        vo.setContinuousDays(continuous);
        vo.setTodayPoints(rule.getSignDailyPoints() == null ? 0 : rule.getSignDailyPoints());
        vo.setMonthSigned(monthSigned);
        return vo;
    }

    @Override
    public IPage<MallPointsGoods> adminGoodsPage(Page<MallPointsGoods> page, String keywords, Boolean status) {
        LambdaQueryWrapper<MallPointsGoods> lqw = Wrappers.lambdaQuery();
        lqw.like(StringUtils.hasText(keywords), MallPointsGoods::getProductName, keywords);
        lqw.eq(status != null, MallPointsGoods::getStatus, status);
        lqw.orderByDesc(MallPointsGoods::getSort).orderByDesc(MallPointsGoods::getId);
        return super.page(page, lqw);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long saveGoods(PointsGoodsSaveReq req) {
        MallProduct product = requireProduct(req.getProductId());
        MallProductAttrValue sku = requireSku(req.getSkuId(), req.getProductId());
        validateGoods(req, sku);
        MallPointsGoods goods = new MallPointsGoods();
        applyGoods(goods, req, product, sku);
        goods.setSold(0);
        super.save(goods);
        return goods.getId();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateGoods(PointsGoodsSaveReq req) {
        if (req.getId() == null) {
            throw new CheckedException("兑换商品ID不能为空");
        }
        MallPointsGoods goods = super.getById(req.getId());
        if (goods == null) {
            throw new CheckedException("兑换商品不存在");
        }
        MallProduct product = requireProduct(req.getProductId());
        MallProductAttrValue sku = requireSku(req.getSkuId(), req.getProductId());
        validateGoods(req, sku);
        applyGoods(goods, req, product, sku);
        super.updateById(goods);
    }

    @Override
    public void updateGoodsStatus(Long id, Boolean status) {
        MallPointsGoods goods = super.getById(id);
        if (goods == null) {
            throw new CheckedException("兑换商品不存在");
        }
        if (Boolean.TRUE.equals(status) && (goods.getStock() == null || goods.getStock() <= 0)) {
            throw new CheckedException("兑换库存为0，请先追加库存");
        }
        MallPointsGoods update = new MallPointsGoods();
        update.setId(id);
        update.setStatus(status);
        super.updateById(update);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void addStock(Long id, Integer num) {
        if (num == null || num <= 0) {
            throw new CheckedException("追加库存必须大于0");
        }
        MallPointsGoods goods = super.getById(id);
        if (goods == null) {
            throw new CheckedException("兑换商品不存在");
        }
        MallProductAttrValue sku = requireSku(goods.getSkuId(), goods.getProductId());
        int current = goods.getStock() == null ? 0 : goods.getStock();
        if (current + num > (sku.getStock() == null ? 0 : sku.getStock())) {
            throw new CheckedException("兑换库存不能大于商品SKU库存");
        }
        super.update(Wrappers.<MallPointsGoods>lambdaUpdate()
                .setSql("stock = stock + " + num)
                .eq(MallPointsGoods::getId, id));
    }

    @Override
    public void deleteGoods(Long id) {
        if (super.getById(id) == null) {
            throw new CheckedException("兑换商品不存在");
        }
        super.removeById(id);
    }

    @Override
    public IPage<PointsRecordVo> adminRecordPage(Page<MallPointsRecord> page) {
        IPage<MallPointsRecord> result = recordMapper.selectPage(page, Wrappers.<MallPointsRecord>lambdaQuery()
                .orderByDesc(MallPointsRecord::getId));
        Page<PointsRecordVo> voPage = new Page<>(result.getCurrent(), result.getSize(), result.getTotal());
        if (result.getRecords().isEmpty()) {
            voPage.setRecords(new ArrayList<>());
            return voPage;
        }
        List<Long> userIds = result.getRecords().stream()
                .map(MallPointsRecord::getUserId).filter(Objects::nonNull).distinct().toList();
        Map<Long, MallUser> userMap = userIds.isEmpty() ? Map.of()
                : userMapper.selectBatchIds(userIds).stream()
                .collect(Collectors.toMap(MallUser::getId, Function.identity()));
        voPage.setRecords(result.getRecords().stream().map(record -> {
            PointsRecordVo vo = new PointsRecordVo();
            vo.setId(record.getId());
            vo.setOrderId(record.getOrderId());
            vo.setOrderNo(record.getOrderNo());
            vo.setUserId(record.getUserId());
            MallUser user = userMap.get(record.getUserId());
            vo.setNickname(user == null ? "-" : user.getNickname());
            vo.setGoodsId(record.getGoodsId());
            vo.setGoodsName(record.getGoodsName());
            vo.setPointsUsed(record.getPointsUsed());
            vo.setCashPaid(record.getCashPaid());
            vo.setNum(record.getNum());
            vo.setStatus(record.getStatus());
            vo.setCreateTime(record.getCreateTime());
            vo.setUpdateTime(record.getUpdateTime());
            return vo;
        }).collect(Collectors.toList()));
        return voPage;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void adjust(Long userId, Integer change, String remark) {
        if (change == null || change == 0) {
            throw new CheckedException("调整积分不能为0");
        }
        MallUser user = userMapper.selectById(userId);
        if (user == null) {
            throw new CheckedException("用户不存在");
        }
        LambdaUpdateWrapper<MallUser> update = Wrappers.lambdaUpdate();
        if (change > 0) {
            update.setSql("integral = integral + " + change);
        } else {
            update.setSql("integral = integral - " + (-change));
            update.ge(MallUser::getIntegral, -change);
        }
        update.eq(MallUser::getId, userId);
        if (userMapper.update(null, update) == 0) {
            throw new CheckedException("积分不足，无法扣减");
        }
        MallUser after = userMapper.selectById(userId);
        writeLog(userId, change, after.getIntegral(), "admin", null, remark);
    }

    @Override
    public PointsExchangeResult validateForOrder(Long userId, Long goodsId, int num) {
        if (num <= 0) {
            throw new CheckedException("兑换数量有误");
        }
        MallPointsRule rule = requireRule();
        if (!Boolean.TRUE.equals(rule.getExchangeEnabled())) {
            throw new CheckedException("积分商城未开启");
        }
        MallPointsGoods goods = super.getById(goodsId);
        if (goods == null || !Boolean.TRUE.equals(goods.getStatus())) {
            throw new CheckedException("兑换商品不存在或已下架");
        }
        LocalDateTime now = LocalDateTime.now();
        if (goods.getStartTime() != null && now.isBefore(goods.getStartTime())) {
            throw new CheckedException("兑换还未开始");
        }
        if (goods.getEndTime() != null && now.isAfter(goods.getEndTime())) {
            throw new CheckedException("兑换已结束");
        }
        int stock = goods.getStock() == null ? 0 : goods.getStock();
        if (stock < num) {
            throw new CheckedException("兑换库存不足");
        }
        BigDecimal cash = goods.getCashPrice() == null ? BigDecimal.ZERO : goods.getCashPrice();
        if (cash.signum() > 0 && !Boolean.TRUE.equals(rule.getCashEnabled())) {
            throw new CheckedException("当前不支持积分+现金兑换");
        }
        int points = (goods.getPoints() == null ? 0 : goods.getPoints()) * num;
        MallUser user = userMapper.selectById(userId);
        if (user == null) {
            throw new CheckedException("用户不存在");
        }
        if ((user.getIntegral() == null ? 0 : user.getIntegral()) < points) {
            throw new CheckedException("积分不足");
        }
        if (goods.getLimitPerUser() != null && goods.getLimitPerUser() > 0) {
            long count = recordMapper.selectCount(Wrappers.<MallPointsRecord>lambdaQuery()
                    .eq(MallPointsRecord::getUserId, userId)
                    .eq(MallPointsRecord::getGoodsId, goodsId)
                    .ne(MallPointsRecord::getStatus, "cancelled"));
            if (count >= goods.getLimitPerUser()) {
                throw new CheckedException("已达到每人限兑数量");
            }
        }
        if (rule.getDailyLimit() != null && rule.getDailyLimit() > 0) {
            long today = recordMapper.selectCount(Wrappers.<MallPointsRecord>lambdaQuery()
                    .eq(MallPointsRecord::getUserId, userId)
                    .ne(MallPointsRecord::getStatus, "cancelled")
                    .ge(MallPointsRecord::getCreateTime, LocalDate.now().atStartOfDay()));
            if (today >= rule.getDailyLimit()) {
                throw new CheckedException("今日兑换次数已用完");
            }
        }
        PointsExchangeResult result = new PointsExchangeResult();
        result.setGoodsId(goods.getId());
        result.setProductId(goods.getProductId());
        result.setSkuId(goods.getSkuId());
        result.setProductName(goods.getProductName());
        result.setSkuName(goods.getSkuName());
        result.setImage(goods.getImage());
        result.setPoints(goods.getPoints());
        result.setCashPrice(cash);
        result.setNum(num);
        result.setPointsUsed(points);
        return result;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deductForOrder(Long userId, PointsExchangeResult result, Long orderId, String orderNo) {
        int points = result.getPointsUsed() == null ? 0 : result.getPointsUsed();
        int num = result.getNum() == null ? 1 : result.getNum();
        LambdaUpdateWrapper<MallUser> userUpdate = Wrappers.lambdaUpdate();
        userUpdate.setSql("integral = integral - " + points);
        userUpdate.eq(MallUser::getId, userId);
        userUpdate.ge(MallUser::getIntegral, points);
        if (userMapper.update(null, userUpdate) == 0) {
            throw new CheckedException("积分不足");
        }
        LambdaUpdateWrapper<MallPointsGoods> goodsUpdate = Wrappers.lambdaUpdate();
        goodsUpdate.setSql("stock = stock - " + num);
        goodsUpdate.setSql("sold = sold + " + num);
        goodsUpdate.eq(MallPointsGoods::getId, result.getGoodsId());
        goodsUpdate.ge(MallPointsGoods::getStock, num);
        if (!super.update(goodsUpdate)) {
            throw new CheckedException("兑换库存不足");
        }
        MallUser user = userMapper.selectById(userId);
        writeLog(userId, -points, user.getIntegral(), "exchange", orderId,
                "兑换商品：" + result.getProductName());

        MallPointsRecord record = new MallPointsRecord();
        record.setOrderId(orderId);
        record.setOrderNo(orderNo);
        record.setUserId(userId);
        record.setGoodsId(result.getGoodsId());
        record.setGoodsName(result.getProductName());
        record.setPointsUsed(points);
        record.setCashPaid(result.getCashPrice() == null ? BigDecimal.ZERO : result.getCashPrice());
        record.setNum(num);
        record.setStatus("paid");
        recordMapper.insert(record);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void cancelOrder(Long orderId) {
        returnExchange(orderId, "cancelled");
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void refundOrder(Long orderId) {
        returnExchange(orderId, "refunded");
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void awardForOrder(Long orderId, Long userId, BigDecimal payPrice, Integer orderType) {
        if (Integer.valueOf(1).equals(orderType)) {
            return;
        }
        MallPointsRule rule = requireRule();
        if (!Boolean.TRUE.equals(rule.getEarnEnabled()) || payPrice == null) {
            return;
        }
        long exists = logMapper.selectCount(Wrappers.<MallPointsLog>lambdaQuery()
                .eq(MallPointsLog::getOrderId, orderId)
                .eq(MallPointsLog::getType, "order_reward"));
        if (exists > 0) {
            return;
        }
        BigDecimal rate = rule.getEarnRate() == null ? BigDecimal.ONE : rule.getEarnRate();
        MallUser levelUser = userMapper.selectById(userId);
        if (levelUser != null) {
            MallUserLevel level = levelService.levelForGrowth(
                    levelUser.getGrowth() == null ? 0 : levelUser.getGrowth());
            if (level != null && level.getPointsRate() != null && level.getPointsRate().signum() > 0) {
                rate = rate.multiply(level.getPointsRate());
            }
        }
        int points = payPrice.multiply(rate).setScale(0, RoundingMode.DOWN).intValue();
        if (points <= 0) {
            return;
        }
        LambdaUpdateWrapper<MallUser> update = Wrappers.lambdaUpdate();
        update.setSql("integral = integral + " + points);
        update.eq(MallUser::getId, userId);
        if (userMapper.update(null, update) == 0) {
            return;
        }
        MallUser user = userMapper.selectById(userId);
        writeLog(userId, points, user.getIntegral(), "order_reward", orderId, "确认收货送积分");
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deductPointsForOrder(Long userId, int points, Long orderId, String orderNo) {
        if (points <= 0) {
            return;
        }
        long exists = logMapper.selectCount(Wrappers.<MallPointsLog>lambdaQuery()
                .eq(MallPointsLog::getOrderId, orderId)
                .eq(MallPointsLog::getType, "order_deduct"));
        if (exists > 0) {
            return;
        }
        LambdaUpdateWrapper<MallUser> update = Wrappers.lambdaUpdate();
        update.setSql("integral = integral - " + points);
        update.eq(MallUser::getId, userId);
        update.ge(MallUser::getIntegral, points);
        if (userMapper.update(null, update) == 0) {
            throw new CheckedException("积分不足，请关闭积分抵扣或减少购买数量");
        }
        MallUser user = userMapper.selectById(userId);
        writeLog(userId, -points, user.getIntegral(), "order_deduct", orderId,
                "下单积分抵扣" + points + "积分（订单" + orderNo + "）");
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void returnPointsForOrder(Long orderId) {
        MallPointsLog deduct = logMapper.selectOne(Wrappers.<MallPointsLog>lambdaQuery()
                .eq(MallPointsLog::getOrderId, orderId)
                .eq(MallPointsLog::getType, "order_deduct")
                .last("limit 1"), false);
        if (deduct == null) {
            return;
        }
        long returned = logMapper.selectCount(Wrappers.<MallPointsLog>lambdaQuery()
                .eq(MallPointsLog::getOrderId, orderId)
                .eq(MallPointsLog::getType, "order_deduct_return"));
        if (returned > 0) {
            return;
        }
        int points = deduct.getChangeValue() == null ? 0 : -deduct.getChangeValue();
        if (points <= 0) {
            return;
        }
        LambdaUpdateWrapper<MallUser> update = Wrappers.lambdaUpdate();
        update.setSql("integral = integral + " + points);
        update.eq(MallUser::getId, deduct.getUserId());
        if (userMapper.update(null, update) == 0) {
            return;
        }
        MallUser user = userMapper.selectById(deduct.getUserId());
        writeLog(deduct.getUserId(), points, user.getIntegral(), "order_deduct_return",
                orderId, "取消/退款返还抵扣积分");
    }

    private void returnExchange(Long orderId, String status) {
        MallPointsRecord record = recordMapper.selectOne(Wrappers.<MallPointsRecord>lambdaQuery()
                .eq(MallPointsRecord::getOrderId, orderId)
                .eq(MallPointsRecord::getStatus, "paid")
                .last("limit 1"), false);
        if (record == null) {
            return;
        }
        LambdaUpdateWrapper<MallPointsRecord> recordUpdate = Wrappers.lambdaUpdate();
        recordUpdate.set(MallPointsRecord::getStatus, status);
        recordUpdate.eq(MallPointsRecord::getId, record.getId());
        recordUpdate.eq(MallPointsRecord::getStatus, "paid");
        if (recordMapper.update(null, recordUpdate) == 0) {
            return;
        }
        LambdaUpdateWrapper<MallUser> userUpdate = Wrappers.lambdaUpdate();
        userUpdate.setSql("integral = integral + " + record.getPointsUsed());
        userUpdate.eq(MallUser::getId, record.getUserId());
        userMapper.update(null, userUpdate);
        MallUser user = userMapper.selectById(record.getUserId());
        writeLog(record.getUserId(), record.getPointsUsed(), user.getIntegral(),
                "exchange_return", orderId, "兑换取消退回积分");

        LambdaUpdateWrapper<MallPointsGoods> goodsUpdate = Wrappers.lambdaUpdate();
        goodsUpdate.setSql("stock = stock + " + record.getNum());
        goodsUpdate.setSql("sold = GREATEST(sold - " + record.getNum() + ", 0)");
        goodsUpdate.eq(MallPointsGoods::getId, record.getGoodsId());
        super.update(goodsUpdate);
    }

    private void writeLog(Long userId, int change, int balance, String type,
                          Long orderId, String remark) {
        MallPointsLog log = new MallPointsLog();
        log.setUserId(userId);
        log.setChangeValue(change);
        log.setBalance(balance);
        log.setType(type);
        log.setOrderId(orderId);
        log.setRemark(remark);
        MallPointsRule rule = findRule();
        if (rule != null && rule.getExpiryDays() != null && rule.getExpiryDays() > 0) {
            log.setExpireTime(LocalDateTime.now().plusDays(rule.getExpiryDays()));
        }
        logMapper.insert(log);
    }

    private MallPointsRule findRule() {
        return ruleMapper.selectOne(Wrappers.<MallPointsRule>lambdaQuery()
                .last("limit 1"), false);
    }

    private MallPointsRule requireRule() {
        MallPointsRule rule = findRule();
        if (rule == null) {
            rule = new MallPointsRule();
            rule.setEarnEnabled(true);
            rule.setEarnRate(BigDecimal.ONE);
            rule.setExpiryDays(365);
            rule.setExchangeEnabled(false);
            rule.setCashEnabled(true);
            rule.setShippingFee(BigDecimal.ZERO);
            rule.setDailyLimit(0);
            rule.setSignEnabled(false);
            rule.setSignDailyPoints(5);
            rule.setDeductEnabled(false);
            rule.setDeductRate(100);
            rule.setDeductMaxPercent(50);
            ruleMapper.insert(rule);
        }
        return rule;
    }

    private PointsRuleVo toRuleVo(MallPointsRule rule) {
        PointsRuleVo vo = new PointsRuleVo();
        vo.setEarnEnabled(rule.getEarnEnabled());
        vo.setEarnRate(rule.getEarnRate());
        vo.setExpiryDays(rule.getExpiryDays());
        vo.setExchangeEnabled(rule.getExchangeEnabled());
        vo.setCashEnabled(rule.getCashEnabled());
        vo.setShippingFee(rule.getShippingFee());
        vo.setDailyLimit(rule.getDailyLimit());
        vo.setSignEnabled(rule.getSignEnabled());
        vo.setSignDailyPoints(rule.getSignDailyPoints());
        vo.setDeductEnabled(rule.getDeductEnabled());
        vo.setDeductRate(rule.getDeductRate());
        vo.setDeductMaxPercent(rule.getDeductMaxPercent());
        return vo;
    }

    private AppPointsGoodsVo toGoodsVo(MallPointsGoods goods) {
        AppPointsGoodsVo vo = new AppPointsGoodsVo();
        vo.setId(goods.getId());
        vo.setProductId(goods.getProductId());
        vo.setSkuId(goods.getSkuId());
        vo.setProductName(goods.getProductName());
        vo.setSkuName(goods.getSkuName());
        vo.setImage(goods.getImage());
        vo.setPoints(goods.getPoints());
        vo.setCashPrice(goods.getCashPrice());
        vo.setStock(goods.getStock());
        vo.setSold(goods.getSold());
        vo.setLimitPerUser(goods.getLimitPerUser());
        vo.setStartTime(goods.getStartTime());
        vo.setEndTime(goods.getEndTime());
        return vo;
    }

    private MallProduct requireProduct(Long productId) {
        MallProduct product = productService.getById(productId);
        if (product == null || !Boolean.TRUE.equals(product.getIsShow())) {
            throw new CheckedException("商品不存在或已下架");
        }
        return product;
    }

    private MallProductAttrValue requireSku(Long skuId, Long productId) {
        MallProductAttrValue sku = attrValueService.getById(skuId);
        if (sku == null || !productId.equals(sku.getProductId())) {
            throw new CheckedException("商品规格不存在");
        }
        if (!Boolean.TRUE.equals(sku.getIsShow())) {
            throw new CheckedException("商品规格已下架");
        }
        return sku;
    }

    private void validateGoods(PointsGoodsSaveReq req, MallProductAttrValue sku) {
        if (req.getPoints() == null || req.getPoints() <= 0) {
            throw new CheckedException("兑换积分必须大于0");
        }
        BigDecimal cash = req.getCashPrice() == null ? BigDecimal.ZERO : req.getCashPrice();
        if (sku.getPrice() != null && cash.compareTo(sku.getPrice()) >= 0) {
            throw new CheckedException("补付现金必须小于商品售价");
        }
        if (req.getStock() == null || req.getStock() <= 0) {
            throw new CheckedException("兑换库存必须大于0");
        }
        if (req.getStock() > (sku.getStock() == null ? 0 : sku.getStock())) {
            throw new CheckedException("兑换库存不能大于商品SKU库存");
        }
        if (req.getStartTime() != null && req.getEndTime() != null
                && !req.getEndTime().isAfter(req.getStartTime())) {
            throw new CheckedException("兑换结束时间必须晚于开始时间");
        }
    }

    private void applyGoods(MallPointsGoods goods, PointsGoodsSaveReq req,
                            MallProduct product, MallProductAttrValue sku) {
        goods.setProductId(product.getId());
        goods.setSkuId(sku.getId());
        goods.setProductName(product.getStoreName());
        goods.setSkuName(sku.getSuk());
        goods.setImage(StringUtils.hasText(sku.getImage()) ? sku.getImage() : product.getImage());
        goods.setPoints(req.getPoints());
        goods.setCashPrice(req.getCashPrice() == null ? BigDecimal.ZERO : req.getCashPrice());
        goods.setStock(req.getStock());
        goods.setStartTime(req.getStartTime());
        goods.setEndTime(req.getEndTime());
        goods.setLimitPerUser(req.getLimitPerUser() == null ? 0 : req.getLimitPerUser());
        goods.setSort(req.getSort() == null ? 0 : req.getSort());
        goods.setStatus(Boolean.TRUE.equals(req.getStatus()) && req.getStock() > 0);
    }
}