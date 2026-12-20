package com.bill.portal.mall.marketing.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.bill.portal.common.core.exception.CheckedException;
import com.bill.portal.mall.marketing.entity.MallCoupon;
import com.bill.portal.mall.marketing.entity.MallCouponUser;
import com.bill.portal.mall.marketing.mapper.MallCouponMapper;
import com.bill.portal.mall.marketing.mapper.MallCouponUserMapper;
import com.bill.portal.mall.marketing.service.IMallCouponUserService;
import com.bill.portal.mall.marketing.vo.AppCouponVo;
import com.bill.portal.mall.marketing.vo.CouponUseResult;
import com.bill.portal.mall.marketing.vo.UserCouponVo;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * 用户优惠券 Service 实现
 */
@Service
@RequiredArgsConstructor
public class MallCouponUserServiceImpl extends ServiceImpl<MallCouponUserMapper, MallCouponUser>
        implements IMallCouponUserService {

    private static final int DEFAULT_DAY = 7;

    private final MallCouponMapper couponMapper;

    @Override
    public List<AppCouponVo> listAvailable(int limit, Long userId) {
        int size = Math.max(1, Math.min(limit, 50));
        LocalDateTime now = LocalDateTime.now();
        LambdaQueryWrapper<MallCoupon> lqw = Wrappers.lambdaQuery();
        lqw.eq(MallCoupon::getStatus, true)
                .eq(MallCoupon::getType, 1)
                .and(w -> w.isNull(MallCoupon::getReceiveStartTime)
                        .or().le(MallCoupon::getReceiveStartTime, now))
                .and(w -> w.isNull(MallCoupon::getReceiveEndTime)
                        .or().ge(MallCoupon::getReceiveEndTime, now))
                .and(w -> w.eq(MallCoupon::getIsLimited, false)
                        .or().isNull(MallCoupon::getIsLimited)
                        .or().gt(MallCoupon::getLastTotal, 0))
                .orderByDesc(MallCoupon::getSort)
                .orderByDesc(MallCoupon::getId);
        List<MallCoupon> coupons = couponMapper.selectPage(new Page<>(1, size), lqw).getRecords();
        if (coupons.isEmpty()) {
            return Collections.emptyList();
        }

        Set<Long> receivedIds = new HashSet<>();
        if (userId != null) {
            List<Long> couponIds = coupons.stream().map(MallCoupon::getId).toList();
            List<MallCouponUser> owned = super.list(Wrappers.<MallCouponUser>lambdaQuery()
                    .eq(MallCouponUser::getUserId, userId)
                    .in(MallCouponUser::getCouponId, couponIds));
            for (MallCouponUser item : owned) {
                receivedIds.add(item.getCouponId());
            }
        }

        List<AppCouponVo> result = new ArrayList<>();
        for (MallCoupon coupon : coupons) {
            AppCouponVo vo = new AppCouponVo();
            vo.setId(coupon.getId());
            vo.setName(coupon.getName());
            vo.setMoney(coupon.getMoney());
            vo.setMinPrice(coupon.getMinPrice());
            vo.setUseType(coupon.getUseType());
            vo.setIsFixedTime(coupon.getIsFixedTime());
            vo.setUseStartTime(coupon.getUseStartTime());
            vo.setUseEndTime(coupon.getUseEndTime());
            vo.setDay(coupon.getDay());
            vo.setIsLimited(coupon.getIsLimited());
            vo.setLastTotal(coupon.getLastTotal());
            vo.setReceiveStartTime(coupon.getReceiveStartTime());
            vo.setReceiveEndTime(coupon.getReceiveEndTime());
            vo.setReceived(receivedIds.contains(coupon.getId()));
            vo.setCreateTime(coupon.getCreateTime());
            result.add(vo);
        }
        return result;
    }

    @Override
    public List<AppCouponVo> listByIds(List<Long> ids, Long userId) {
        if (ids == null || ids.isEmpty()) {
            return Collections.emptyList();
        }
        LambdaQueryWrapper<MallCoupon> lqw = Wrappers.lambdaQuery();
        lqw.in(MallCoupon::getId, ids)
                .eq(MallCoupon::getStatus, true)
                .eq(MallCoupon::getType, 1);
        List<MallCoupon> coupons = couponMapper.selectList(lqw);
        if (coupons.isEmpty()) {
            return Collections.emptyList();
        }
        Map<Long, MallCoupon> byId = new HashMap<>();
        for (MallCoupon coupon : coupons) {
            byId.put(coupon.getId(), coupon);
        }
        Set<Long> receivedIds = new HashSet<>();
        if (userId != null) {
            List<MallCouponUser> owned = super.list(Wrappers.<MallCouponUser>lambdaQuery()
                    .eq(MallCouponUser::getUserId, userId)
                    .in(MallCouponUser::getCouponId, ids));
            for (MallCouponUser item : owned) {
                receivedIds.add(item.getCouponId());
            }
        }
        // 按配置时的顺序返回
        List<AppCouponVo> result = new ArrayList<>();
        for (Long id : ids) {
            MallCoupon coupon = byId.get(id);
            if (coupon == null) {
                continue;
            }
            AppCouponVo vo = new AppCouponVo();
            vo.setId(coupon.getId());
            vo.setName(coupon.getName());
            vo.setMoney(coupon.getMoney());
            vo.setMinPrice(coupon.getMinPrice());
            vo.setUseType(coupon.getUseType());
            vo.setIsFixedTime(coupon.getIsFixedTime());
            vo.setUseStartTime(coupon.getUseStartTime());
            vo.setUseEndTime(coupon.getUseEndTime());
            vo.setDay(coupon.getDay());
            vo.setIsLimited(coupon.getIsLimited());
            vo.setLastTotal(coupon.getLastTotal());
            vo.setReceiveStartTime(coupon.getReceiveStartTime());
            vo.setReceiveEndTime(coupon.getReceiveEndTime());
            vo.setReceived(receivedIds.contains(coupon.getId()));
            vo.setCreateTime(coupon.getCreateTime());
            result.add(vo);
        }
        return result;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void grantNewUserCoupons(Long userId) {
        if (userId == null) {
            return;
        }
        LocalDateTime now = LocalDateTime.now();
        List<MallCoupon> coupons = couponMapper.selectList(Wrappers.<MallCoupon>lambdaQuery()
                .eq(MallCoupon::getStatus, true)
                .eq(MallCoupon::getType, 2)
                .orderByDesc(MallCoupon::getSort)
                .orderByDesc(MallCoupon::getId));
        for (MallCoupon coupon : coupons) {
            if (Boolean.TRUE.equals(coupon.getIsFixedTime())
                    && coupon.getUseEndTime() != null
                    && coupon.getUseEndTime().isBefore(now)) {
                continue;
            }
            long owned = super.count(Wrappers.<MallCouponUser>lambdaQuery()
                    .eq(MallCouponUser::getUserId, userId)
                    .eq(MallCouponUser::getCouponId, coupon.getId()));
            if (owned > 0) {
                continue;
            }
            if (Boolean.TRUE.equals(coupon.getIsLimited())) {
                LambdaUpdateWrapper<MallCoupon> luw = Wrappers.lambdaUpdate();
                luw.setSql("last_total = last_total - 1");
                luw.eq(MallCoupon::getId, coupon.getId());
                luw.eq(MallCoupon::getStatus, true);
                luw.ge(MallCoupon::getLastTotal, 1);
                if (couponMapper.update(null, luw) == 0) {
                    continue;
                }
            }
            LocalDateTime startTime;
            LocalDateTime endTime;
            if (Boolean.TRUE.equals(coupon.getIsFixedTime())) {
                if (coupon.getUseStartTime() == null || coupon.getUseEndTime() == null) {
                    continue;
                }
                startTime = coupon.getUseStartTime();
                endTime = coupon.getUseEndTime();
            } else {
                int days = coupon.getDay() == null || coupon.getDay() <= 0
                        ? DEFAULT_DAY : coupon.getDay();
                startTime = now;
                endTime = now.plusDays(days);
            }
            MallCouponUser userCoupon = new MallCouponUser();
            userCoupon.setCouponId(coupon.getId());
            userCoupon.setUserId(userId);
            userCoupon.setStatus(0);
            userCoupon.setReceiveTime(now);
            userCoupon.setStartTime(startTime);
            userCoupon.setEndTime(endTime);
            try {
                super.save(userCoupon);
            } catch (DuplicateKeyException e) {
                // 已发放过，忽略
            }
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long receive(Long userId, Long couponId) {
        MallCoupon coupon = couponMapper.selectById(couponId);
        if (coupon == null || !Boolean.TRUE.equals(coupon.getStatus())) {
            throw new CheckedException("优惠券不存在或已停用");
        }
        if (!Integer.valueOf(1).equals(coupon.getType())) {
            throw new CheckedException("该优惠券不支持领取");
        }

        LocalDateTime now = LocalDateTime.now();
        if (coupon.getReceiveStartTime() != null && now.isBefore(coupon.getReceiveStartTime())) {
            throw new CheckedException("优惠券还未开始领取");
        }
        if (coupon.getReceiveEndTime() != null && now.isAfter(coupon.getReceiveEndTime())) {
            throw new CheckedException("优惠券领取已结束");
        }

        long owned = super.count(Wrappers.<MallCouponUser>lambdaQuery()
                .eq(MallCouponUser::getUserId, userId)
                .eq(MallCouponUser::getCouponId, couponId));
        if (owned > 0) {
            throw new CheckedException("您已领取过该优惠券");
        }

        if (Boolean.TRUE.equals(coupon.getIsLimited())) {
            LambdaUpdateWrapper<MallCoupon> luw = Wrappers.lambdaUpdate();
            luw.setSql("last_total = last_total - 1");
            luw.eq(MallCoupon::getId, couponId);
            luw.eq(MallCoupon::getStatus, true);
            luw.ge(MallCoupon::getLastTotal, 1);
            if (couponMapper.update(null, luw) == 0) {
                throw new CheckedException("优惠券已领完");
            }
        }

        LocalDateTime startTime;
        LocalDateTime endTime;
        if (Boolean.TRUE.equals(coupon.getIsFixedTime())) {
            if (coupon.getUseStartTime() == null || coupon.getUseEndTime() == null) {
                throw new CheckedException("优惠券使用时间未配置");
            }
            if (coupon.getUseEndTime().isBefore(now)) {
                throw new CheckedException("优惠券已过期");
            }
            startTime = coupon.getUseStartTime();
            endTime = coupon.getUseEndTime();
        } else {
            int days = coupon.getDay() == null || coupon.getDay() <= 0
                    ? DEFAULT_DAY : coupon.getDay();
            startTime = now;
            endTime = now.plusDays(days);
        }

        MallCouponUser userCoupon = new MallCouponUser();
        userCoupon.setCouponId(couponId);
        userCoupon.setUserId(userId);
        userCoupon.setStatus(0);
        userCoupon.setReceiveTime(now);
        userCoupon.setStartTime(startTime);
        userCoupon.setEndTime(endTime);
        try {
            super.save(userCoupon);
        } catch (DuplicateKeyException e) {
            throw new CheckedException("您已领取过该优惠券");
        }
        return userCoupon.getId();
    }

    @Override
    public List<UserCouponVo> my(Long userId, Integer status) {
        List<MallCouponUser> list = super.list(Wrappers.<MallCouponUser>lambdaQuery()
                .eq(MallCouponUser::getUserId, userId)
                .orderByDesc(MallCouponUser::getId));
        if (list.isEmpty()) {
            return Collections.emptyList();
        }
        Map<Long, MallCoupon> couponMap = loadCouponMap(list);
        LocalDateTime now = LocalDateTime.now();
        List<UserCouponVo> result = new ArrayList<>();
        for (MallCouponUser item : list) {
            MallCoupon coupon = couponMap.get(item.getCouponId());
            if (coupon == null) {
                continue;
            }
            int effective = effectiveStatus(item, now);
            if (status != null && effective != status) {
                continue;
            }
            UserCouponVo vo = baseVo(item, coupon);
            vo.setStatus(effective);
            result.add(vo);
        }
        return result;
    }

    @Override
    public List<UserCouponVo> listForOrder(Long userId, List<Long> productIds,
                                           List<String> cateIds, BigDecimal proTotal) {
        LocalDateTime now = LocalDateTime.now();
        List<MallCouponUser> list = super.list(Wrappers.<MallCouponUser>lambdaQuery()
                .eq(MallCouponUser::getUserId, userId)
                .eq(MallCouponUser::getStatus, 0)
                .ge(MallCouponUser::getEndTime, now)
                .orderByAsc(MallCouponUser::getEndTime)
                .orderByDesc(MallCouponUser::getId));
        if (list.isEmpty()) {
            return Collections.emptyList();
        }
        Map<Long, MallCoupon> couponMap = loadCouponMap(list);
        List<UserCouponVo> result = new ArrayList<>();
        for (MallCouponUser item : list) {
            MallCoupon coupon = couponMap.get(item.getCouponId());
            if (coupon == null) {
                continue;
            }
            UserCouponVo vo = baseVo(item, coupon);
            String reason = unavailableReason(item, coupon, productIds, cateIds, proTotal, now);
            vo.setUsable(reason.isEmpty());
            vo.setReason(reason);
            vo.setDiscount(reason.isEmpty() ? discountOf(coupon, proTotal) : BigDecimal.ZERO);
            result.add(vo);
        }
        return result;
    }

    @Override
    public CouponUseResult validateForOrder(Long userId, Long couponId, List<Long> productIds,
                                            List<String> cateIds, BigDecimal proTotal) {
        MallCouponUser item = super.getOne(Wrappers.<MallCouponUser>lambdaQuery()
                .eq(MallCouponUser::getId, couponId)
                .eq(MallCouponUser::getUserId, userId)
                .last("limit 1"), false);
        if (item == null) {
            throw new CheckedException("优惠券不存在");
        }
        if (!Integer.valueOf(0).equals(item.getStatus())) {
            throw new CheckedException("优惠券已使用或已过期");
        }
        MallCoupon coupon = couponMapper.selectById(item.getCouponId());
        if (coupon == null) {
            throw new CheckedException("优惠券不存在");
        }
        String reason = unavailableReason(item, coupon, productIds, cateIds, proTotal,
                LocalDateTime.now());
        if (!reason.isEmpty()) {
            throw new CheckedException(reason);
        }
        return new CouponUseResult(item.getId(), coupon.getId(), coupon.getName(),
                discountOf(coupon, proTotal));
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void markUsed(Long userId, Long couponId, Long orderId) {
        LambdaUpdateWrapper<MallCouponUser> luw = Wrappers.lambdaUpdate();
        luw.set(MallCouponUser::getStatus, 1);
        luw.set(MallCouponUser::getOrderId, orderId);
        luw.set(MallCouponUser::getUseTime, LocalDateTime.now());
        luw.eq(MallCouponUser::getId, couponId);
        luw.eq(MallCouponUser::getUserId, userId);
        luw.eq(MallCouponUser::getStatus, 0);
        luw.ge(MallCouponUser::getEndTime, LocalDateTime.now());
        if (!super.update(luw)) {
            throw new CheckedException("优惠券已不可用，请重新选择");
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void returnByOrder(Long orderId) {
        MallCouponUser item = super.getOne(Wrappers.<MallCouponUser>lambdaQuery()
                .eq(MallCouponUser::getOrderId, orderId)
                .eq(MallCouponUser::getStatus, 1)
                .last("limit 1"), false);
        if (item == null) {
            return;
        }
        int status = item.getEndTime() != null && item.getEndTime().isBefore(LocalDateTime.now())
                ? 2 : 0;
        LambdaUpdateWrapper<MallCouponUser> luw = Wrappers.lambdaUpdate();
        luw.set(MallCouponUser::getStatus, status);
        luw.set(MallCouponUser::getOrderId, null);
        luw.set(MallCouponUser::getUseTime, null);
        luw.eq(MallCouponUser::getId, item.getId());
        luw.eq(MallCouponUser::getOrderId, orderId);
        luw.eq(MallCouponUser::getStatus, 1);
        super.update(luw);
    }

    private Map<Long, MallCoupon> loadCouponMap(List<MallCouponUser> list) {
        List<Long> couponIds = list.stream().map(MallCouponUser::getCouponId).distinct().toList();
        List<MallCoupon> coupons = couponMapper.selectBatchIds(couponIds);
        Map<Long, MallCoupon> map = new HashMap<>();
        for (MallCoupon coupon : coupons) {
            map.put(coupon.getId(), coupon);
        }
        return map;
    }

    private UserCouponVo baseVo(MallCouponUser item, MallCoupon coupon) {
        UserCouponVo vo = new UserCouponVo();
        vo.setId(item.getId());
        vo.setCouponId(item.getCouponId());
        vo.setName(coupon.getName());
        vo.setMoney(coupon.getMoney());
        vo.setMinPrice(coupon.getMinPrice());
        vo.setUseType(coupon.getUseType());
        vo.setStatus(item.getStatus());
        vo.setReceiveTime(item.getReceiveTime());
        vo.setStartTime(item.getStartTime());
        vo.setEndTime(item.getEndTime());
        vo.setUseTime(item.getUseTime());
        vo.setOrderId(item.getOrderId());
        return vo;
    }

    private int effectiveStatus(MallCouponUser item, LocalDateTime now) {
        if (Integer.valueOf(0).equals(item.getStatus())
                && item.getEndTime() != null && item.getEndTime().isBefore(now)) {
            return 2;
        }
        return item.getStatus() == null ? 0 : item.getStatus();
    }

    private String unavailableReason(MallCouponUser item, MallCoupon coupon,
                                     List<Long> productIds, List<String> cateIds,
                                     BigDecimal proTotal, LocalDateTime now) {
        if (!Boolean.TRUE.equals(coupon.getStatus())) {
            return "优惠券已停用";
        }
        if (item.getStartTime() != null && now.isBefore(item.getStartTime())) {
            return "未到使用时间";
        }
        if (item.getEndTime() != null && now.isAfter(item.getEndTime())) {
            return "优惠券已过期";
        }
        if (coupon.getMinPrice() != null && proTotal.compareTo(coupon.getMinPrice()) < 0) {
            return "未满足最低消费";
        }
        int useType = coupon.getUseType() == null ? 1 : coupon.getUseType();
        if (useType == 1) {
            return "";
        }
        List<Long> targetIds = parseIds(coupon.getPrimaryKey());
        if (targetIds.isEmpty()) {
            return "优惠券使用范围未配置";
        }
        if (useType == 2) {
            if (productIds == null || productIds.isEmpty()) {
                return "不适用于当前商品";
            }
            for (Long id : targetIds) {
                if (productIds.contains(id)) {
                    return "";
                }
            }
            return "不适用于当前商品";
        }
        if (useType == 3) {
            if (cateIds == null || cateIds.isEmpty()) {
                return "不适用于当前商品";
            }
            Set<String> cateSet = new HashSet<>(cateIds);
            for (Long id : targetIds) {
                if (cateSet.contains(String.valueOf(id))) {
                    return "";
                }
            }
            return "不适用于当前商品";
        }
        return "优惠券使用范围错误";
    }

    private BigDecimal discountOf(MallCoupon coupon, BigDecimal proTotal) {
        if (coupon.getMoney() == null || proTotal == null) {
            return BigDecimal.ZERO;
        }
        return coupon.getMoney().min(proTotal);
    }

    private List<Long> parseIds(String value) {
        if (value == null || value.isBlank()) {
            return Collections.emptyList();
        }
        List<Long> ids = new ArrayList<>();
        for (String part : value.split(",")) {
            try {
                ids.add(Long.valueOf(part.trim()));
            } catch (NumberFormatException e) {
                // 忽略非法 ID
            }
        }
        return ids;
    }
}