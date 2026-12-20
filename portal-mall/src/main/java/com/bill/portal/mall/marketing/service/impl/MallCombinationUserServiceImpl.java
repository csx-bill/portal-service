package com.bill.portal.mall.marketing.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.bill.portal.common.core.exception.CheckedException;
import com.bill.portal.mall.marketing.entity.MallCombination;
import com.bill.portal.mall.marketing.entity.MallCombinationMember;
import com.bill.portal.mall.marketing.entity.MallCombinationTeam;
import com.bill.portal.mall.marketing.entity.MallMarketingAttrValue;
import com.bill.portal.mall.marketing.mapper.MallCombinationMemberMapper;
import com.bill.portal.mall.marketing.mapper.MallCombinationTeamMapper;
import com.bill.portal.mall.marketing.mapper.MallMarketingAttrValueMapper;
import com.bill.portal.mall.marketing.service.IMallCombinationService;
import com.bill.portal.mall.marketing.service.IMallCombinationUserService;
import com.bill.portal.mall.marketing.vo.AppCombinationDetailVo;
import com.bill.portal.mall.marketing.vo.AppCombinationSkuVo;
import com.bill.portal.mall.marketing.vo.AppCombinationTeamVo;
import com.bill.portal.mall.marketing.vo.AppCombinationVo;
import com.bill.portal.mall.marketing.vo.CombinationOrderResult;
import com.bill.portal.mall.pay.service.MallWxSubscribeService;
import com.bill.portal.mall.user.entity.MallUser;
import com.bill.portal.mall.user.service.IMallUserService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 小程序拼团参与 Service 实现
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class MallCombinationUserServiceImpl
        extends ServiceImpl<MallCombinationTeamMapper, MallCombinationTeam>
        implements IMallCombinationUserService {

    private final IMallCombinationService combinationService;
    private final MallCombinationMemberMapper memberMapper;
    private final MallMarketingAttrValueMapper marketingSkuMapper;
    private final IMallUserService userService;
    private final MallWxSubscribeService subscribeService;

    @Override
    public List<AppCombinationVo> appList(int limit) {
        int size = Math.max(1, Math.min(limit, 50));
        LocalDateTime now = LocalDateTime.now();
        List<MallCombination> list = combinationService.list(Wrappers.<MallCombination>lambdaQuery()
                .eq(MallCombination::getIsShow, true)
                .orderByDesc(MallCombination::getSort)
                .orderByDesc(MallCombination::getId));
        List<AppCombinationVo> result = new ArrayList<>();
        for (MallCombination combination : list) {
            if (combination.getStopTime() != null && now.isAfter(combination.getStopTime())) {
                continue;
            }
            result.add(buildActivity(combination));
            if (result.size() >= size) {
                break;
            }
        }
        return result;
    }

    @Override
    public AppCombinationDetailVo appDetail(Long combinationId, Long userId) {
        MallCombination combination = combinationService.getById(combinationId);
        if (combination == null || !Boolean.TRUE.equals(combination.getIsShow())) {
            throw new CheckedException("拼团活动不存在或已结束");
        }
        AppCombinationDetailVo vo = new AppCombinationDetailVo();
        vo.setCombination(buildActivity(combination));
        vo.setContent(combination.getContent());
        List<MallMarketingAttrValue> skuRows = marketingSkuMapper.selectList(
                Wrappers.<MallMarketingAttrValue>lambdaQuery()
                        .eq(MallMarketingAttrValue::getActivityType, 3)
                        .eq(MallMarketingAttrValue::getActivityId, combinationId)
                        .eq(MallMarketingAttrValue::getIsShow, true)
                        .orderByAsc(MallMarketingAttrValue::getId));
        List<AppCombinationSkuVo> skus = new ArrayList<>();
        for (MallMarketingAttrValue row : skuRows) {
            AppCombinationSkuVo sku = new AppCombinationSkuVo();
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
        vo.setTeams(teams(combinationId));
        return vo;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public AppCombinationTeamVo createTeam(Long userId, Long combinationId) {
        MallCombination combination = requireActive(combinationId);
        int stock = combination.getStock() == null ? 0 : combination.getStock();
        int quota = combination.getQuota() == null ? 0 : combination.getQuota();
        if (stock <= 0 || quota <= 0) {
            throw new CheckedException("拼团商品已抢完");
        }
        MallCombinationTeam existing = super.getOne(Wrappers.<MallCombinationTeam>lambdaQuery()
                .eq(MallCombinationTeam::getCombinationId, combinationId)
                .eq(MallCombinationTeam::getLeaderUserId, userId)
                .eq(MallCombinationTeam::getStatus, 0)
                .gt(MallCombinationTeam::getExpireTime, LocalDateTime.now())
                .last("limit 1"), false);
        if (existing != null) {
            return buildTeam(existing, leaderNames(List.of(existing)));
        }
        LocalDateTime now = LocalDateTime.now();
        int hours = combination.getEffectiveTime() == null || combination.getEffectiveTime() <= 0
                ? 24 : combination.getEffectiveTime();
        MallCombinationTeam team = new MallCombinationTeam();
        team.setCombinationId(combinationId);
        team.setLeaderUserId(userId);
        team.setPeople(combination.getPeople() == null ? 2 : combination.getPeople());
        team.setJoinedCount(0);
        team.setStatus(0);
        team.setExpireTime(now.plusHours(hours));
        super.save(team);
        return buildTeam(team, leaderNames(List.of(team)));
    }

    @Override
    public List<AppCombinationTeamVo> teams(Long combinationId) {
        LocalDateTime now = LocalDateTime.now();
        List<MallCombinationTeam> teams = super.list(Wrappers.<MallCombinationTeam>lambdaQuery()
                .eq(MallCombinationTeam::getCombinationId, combinationId)
                .eq(MallCombinationTeam::getStatus, 0)
                .gt(MallCombinationTeam::getExpireTime, now)
                .apply("joined_count < people")
                .orderByDesc(MallCombinationTeam::getId)
                .last("limit 20"));
        if (teams.isEmpty()) {
            return Collections.emptyList();
        }
        Map<Long, String> names = leaderNames(teams);
        List<AppCombinationTeamVo> result = new ArrayList<>();
        for (MallCombinationTeam team : teams) {
            result.add(buildTeam(team, names));
        }
        return result;
    }

    @Override
    public AppCombinationTeamVo team(Long teamId) {
        MallCombinationTeam team = super.getById(teamId);
        if (team == null) {
            throw new CheckedException("拼团团不存在");
        }
        return buildTeam(team, leaderNames(List.of(team)));
    }

    @Override
    public CombinationOrderResult validateForOrder(Long userId, Long combinationId,
                                                   Long activitySkuId, Long teamId, int num) {
        MallCombination combination = requireActive(combinationId);
        if (combination.getOnceNum() != null && num > combination.getOnceNum()) {
            throw new CheckedException("单次购买数量不能超过" + combination.getOnceNum() + "件");
        }
        MallCombinationTeam team = super.getById(teamId);
        if (team == null || !combinationId.equals(team.getCombinationId())) {
            throw new CheckedException("拼团团不存在");
        }
        LocalDateTime now = LocalDateTime.now();
        if (!Integer.valueOf(0).equals(team.getStatus())) {
            throw new CheckedException("该团已结束");
        }
        if (!team.getExpireTime().isAfter(now)) {
            throw new CheckedException("该团已过期");
        }
        int people = team.getPeople() == null ? 0 : team.getPeople();
        int joined = team.getJoinedCount() == null ? 0 : team.getJoinedCount();
        if (joined >= people) {
            throw new CheckedException("该团已满员");
        }
        long inTeam = memberMapper.selectCount(Wrappers.<MallCombinationMember>lambdaQuery()
                .eq(MallCombinationMember::getTeamId, teamId)
                .eq(MallCombinationMember::getUserId, userId));
        if (inTeam > 0) {
            throw new CheckedException("您已在该团中");
        }
        int maxTimes = combination.getNum() == null || combination.getNum() <= 0 ? 1 : combination.getNum();
        long joinedTimes = memberMapper.selectCount(Wrappers.<MallCombinationMember>lambdaQuery()
                .eq(MallCombinationMember::getUserId, userId)
                .eq(MallCombinationMember::getCombinationId, combinationId));
        if (joinedTimes >= maxTimes) {
            throw new CheckedException("您参与该拼团的次数已用完");
        }

        MallMarketingAttrValue sku = marketingSkuMapper.selectById(activitySkuId);
        if (sku == null
                || !Integer.valueOf(3).equals(sku.getActivityType())
                || !combinationId.equals(sku.getActivityId())
                || !Boolean.TRUE.equals(sku.getIsShow())) {
            throw new CheckedException("拼团商品规格不存在");
        }
        int stock = sku.getStock() == null ? 0 : sku.getStock();
        int quota = sku.getQuota() == null ? stock : sku.getQuota();
        if (stock < num || quota < num) {
            throw new CheckedException("拼团商品已抢完");
        }
        CombinationOrderResult result = new CombinationOrderResult();
        result.setCombinationId(combinationId);
        result.setTeamId(teamId);
        result.setActivitySkuId(sku.getId());
        result.setProductId(combination.getProductId());
        result.setTitle(combination.getTitle());
        result.setImage(combination.getImage());
        result.setTempId(combination.getTempId());
        result.setPrice(sku.getPrice());
        return result;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void onOrderPaid(Long orderId, Long userId, Long combinationId, Long teamId) {
        MallCombinationMember exists = memberMapper.selectOne(Wrappers.<MallCombinationMember>lambdaQuery()
                .eq(MallCombinationMember::getOrderId, orderId)
                .last("limit 1"), false);
        if (exists != null) {
            return;
        }
        MallCombinationTeam team = super.getById(teamId);
        if (team == null || !Integer.valueOf(0).equals(team.getStatus())) {
            throw new CheckedException("该团已结束");
        }
        LocalDateTime now = LocalDateTime.now();
        if (!team.getExpireTime().isAfter(now)) {
            throw new CheckedException("该团已过期");
        }
        int people = team.getPeople() == null ? 0 : team.getPeople();
        int joined = team.getJoinedCount() == null ? 0 : team.getJoinedCount();
        if (joined >= people) {
            throw new CheckedException("该团已满员");
        }
        MallCombinationMember member = new MallCombinationMember();
        member.setTeamId(teamId);
        member.setCombinationId(combinationId);
        member.setUserId(userId);
        member.setOrderId(orderId);
        member.setIsLeader(team.getLeaderUserId().equals(userId));
        member.setPaid(true);
        member.setJoinTime(now);
        try {
            memberMapper.insert(member);
        } catch (DuplicateKeyException e) {
            throw new CheckedException("您已在该团中");
        }

        LambdaUpdateWrapper<MallCombinationTeam> luw = Wrappers.lambdaUpdate();
        luw.setSql("joined_count = joined_count + 1");
        luw.eq(MallCombinationTeam::getId, teamId);
        luw.eq(MallCombinationTeam::getStatus, 0);
        luw.lt(MallCombinationTeam::getJoinedCount, people);
        if (!super.update(luw)) {
            throw new CheckedException("该团已满员");
        }
        MallCombination combination = combinationService.getById(combinationId);
        int virtual = combination == null || combination.getVirtualRation() == null
                ? 0 : combination.getVirtualRation();
        if (joined + 1 + virtual >= people) {
            LambdaUpdateWrapper<MallCombinationTeam> success = Wrappers.lambdaUpdate();
            success.set(MallCombinationTeam::getStatus, 1);
            success.set(MallCombinationTeam::getSuccessTime, now);
            success.eq(MallCombinationTeam::getId, teamId);
            success.eq(MallCombinationTeam::getStatus, 0);
            if (super.update(success)) {
                List<MallCombinationMember> members = memberMapper.selectList(
                        Wrappers.<MallCombinationMember>lambdaQuery()
                                .eq(MallCombinationMember::getTeamId, teamId));
                for (MallCombinationMember teamMember : members) {
                    subscribeService.sendGroupResult(teamMember.getUserId(), null, true,
                            "拼团成功，商家将尽快发货");
                }
            }
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void onOrderRefund(Long orderId) {
        MallCombinationMember member = memberMapper.selectOne(Wrappers.<MallCombinationMember>lambdaQuery()
                .eq(MallCombinationMember::getOrderId, orderId)
                .last("limit 1"), false);
        if (member == null) {
            return;
        }
        MallCombinationTeam team = super.getById(member.getTeamId());
        if (team != null && Integer.valueOf(1).equals(team.getStatus())) {
            return;
        }
        memberMapper.deleteById(member.getId());
        if (team != null) {
            LambdaUpdateWrapper<MallCombinationTeam> luw = Wrappers.lambdaUpdate();
            luw.setSql("joined_count = GREATEST(joined_count - 1, 0)");
            luw.eq(MallCombinationTeam::getId, team.getId());
            luw.eq(MallCombinationTeam::getStatus, 0);
            super.update(luw);
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deductStock(Long combinationId, Long activitySkuId, int num) {
        LambdaUpdateWrapper<MallMarketingAttrValue> skuUpdate = Wrappers.lambdaUpdate();
        skuUpdate.setSql("stock = stock - " + num);
        skuUpdate.setSql("quota = quota - " + num);
        skuUpdate.setSql("sales = sales + " + num);
        skuUpdate.setSql("version = version + 1");
        skuUpdate.eq(MallMarketingAttrValue::getId, activitySkuId);
        skuUpdate.eq(MallMarketingAttrValue::getActivityType, 3);
        skuUpdate.eq(MallMarketingAttrValue::getActivityId, combinationId);
        skuUpdate.ge(MallMarketingAttrValue::getStock, num);
        skuUpdate.ge(MallMarketingAttrValue::getQuota, num);
        if (marketingSkuMapper.update(null, skuUpdate) == 0) {
            throw new CheckedException("拼团商品已抢完");
        }
        LambdaUpdateWrapper<MallCombination> parent = Wrappers.lambdaUpdate();
        parent.setSql("stock = stock - " + num);
        parent.setSql("quota = quota - " + num);
        parent.setSql("sales = sales + " + num);
        parent.eq(MallCombination::getId, combinationId);
        parent.ge(MallCombination::getStock, num);
        parent.ge(MallCombination::getQuota, num);
        if (!combinationService.update(parent)) {
            throw new CheckedException("拼团商品已抢完");
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void returnStock(Long combinationId, Long activitySkuId, int num) {
        if (combinationId == null || activitySkuId == null || num <= 0) {
            return;
        }
        LambdaUpdateWrapper<MallMarketingAttrValue> skuUpdate = Wrappers.lambdaUpdate();
        skuUpdate.setSql("stock = stock + " + num);
        skuUpdate.setSql("quota = quota + " + num);
        skuUpdate.setSql("sales = GREATEST(sales - " + num + ", 0)");
        skuUpdate.setSql("version = version + 1");
        skuUpdate.eq(MallMarketingAttrValue::getId, activitySkuId);
        skuUpdate.eq(MallMarketingAttrValue::getActivityType, 3);
        skuUpdate.eq(MallMarketingAttrValue::getActivityId, combinationId);
        marketingSkuMapper.update(null, skuUpdate);
        LambdaUpdateWrapper<MallCombination> parent = Wrappers.lambdaUpdate();
        parent.setSql("stock = stock + " + num);
        parent.setSql("quota = quota + " + num);
        parent.setSql("sales = GREATEST(sales - " + num + ", 0)");
        parent.eq(MallCombination::getId, combinationId);
        combinationService.update(parent);
    }

    private MallCombination requireActive(Long combinationId) {
        MallCombination combination = combinationService.getById(combinationId);
        if (combination == null || !Boolean.TRUE.equals(combination.getIsShow())) {
            throw new CheckedException("拼团活动不存在或已结束");
        }
        LocalDateTime now = LocalDateTime.now();
        if (combination.getStartTime() != null && now.isBefore(combination.getStartTime())) {
            throw new CheckedException("拼团活动还未开始");
        }
        if (combination.getStopTime() != null && now.isAfter(combination.getStopTime())) {
            throw new CheckedException("拼团活动已结束");
        }
        return combination;
    }

    private AppCombinationVo buildActivity(MallCombination combination) {
        AppCombinationVo vo = new AppCombinationVo();
        vo.setId(combination.getId());
        vo.setProductId(combination.getProductId());
        vo.setTitle(combination.getTitle());
        vo.setImage(combination.getImage());
        vo.setPrice(combination.getPrice());
        vo.setOtPrice(combination.getOtPrice());
        vo.setPeople(combination.getPeople());
        vo.setSales(combination.getSales());
        vo.setStock(combination.getStock());
        vo.setQuota(combination.getQuota());
        vo.setQuotaShow(combination.getQuotaShow());
        int quotaShow = combination.getQuotaShow() == null ? 0 : combination.getQuotaShow();
        int sales = combination.getSales() == null ? 0 : combination.getSales();
        vo.setProgress(quotaShow <= 0 ? 0 : Math.min(100, sales * 100 / quotaShow));
        vo.setState(stateOf(combination));
        vo.setStartTime(combination.getStartTime());
        vo.setStopTime(combination.getStopTime());
        vo.setEffectiveTime(combination.getEffectiveTime());
        vo.setOnceNum(combination.getOnceNum());
        vo.setSpecType(combination.getSpecType());
        return vo;
    }

    private AppCombinationTeamVo buildTeam(MallCombinationTeam team, Map<Long, String> names) {
        AppCombinationTeamVo vo = new AppCombinationTeamVo();
        vo.setId(team.getId());
        vo.setCombinationId(team.getCombinationId());
        vo.setLeaderUserId(team.getLeaderUserId());
        vo.setLeaderName(names.getOrDefault(team.getLeaderUserId(), "团长"));
        vo.setPeople(team.getPeople());
        vo.setJoinedCount(team.getJoinedCount());
        vo.setStatus(team.getStatus());
        vo.setExpireTime(team.getExpireTime());
        vo.setSuccessTime(team.getSuccessTime());
        long remaining = team.getExpireTime() == null ? 0
                : Math.max(0, Duration.between(LocalDateTime.now(), team.getExpireTime()).getSeconds());
        vo.setRemainingSeconds(remaining);
        return vo;
    }

    private Map<Long, String> leaderNames(List<MallCombinationTeam> teams) {
        List<Long> ids = teams.stream().map(MallCombinationTeam::getLeaderUserId).distinct().toList();
        Map<Long, String> map = new HashMap<>();
        if (ids.isEmpty()) {
            return map;
        }
        for (MallUser user : userService.listByIds(ids)) {
            map.put(user.getId(), user.getNickname());
        }
        return map;
    }

    private String stateOf(MallCombination combination) {
        LocalDateTime now = LocalDateTime.now();
        if (combination.getStartTime() != null && now.isBefore(combination.getStartTime())) {
            return "upcoming";
        }
        if (combination.getStopTime() != null && now.isAfter(combination.getStopTime())) {
            return "ended";
        }
        return "ongoing";
    }
}