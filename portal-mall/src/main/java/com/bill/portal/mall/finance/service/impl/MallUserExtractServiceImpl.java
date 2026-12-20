package com.bill.portal.mall.finance.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.bill.portal.common.core.exception.CheckedException;
import com.bill.portal.mall.distribution.service.IMallDistributionService;
import com.bill.portal.mall.distribution.vo.DistributionConfigVo;
import com.bill.portal.mall.finance.entity.MallUserBrokerageRecord;
import com.bill.portal.mall.finance.entity.MallUserExtract;
import com.bill.portal.mall.finance.mapper.MallUserBrokerageRecordMapper;
import com.bill.portal.mall.finance.mapper.MallUserExtractMapper;
import com.bill.portal.mall.finance.req.WithdrawApplyReq;
import com.bill.portal.mall.finance.req.WithdrawAuditReq;
import com.bill.portal.mall.finance.req.WithdrawPageQuery;
import com.bill.portal.mall.finance.req.WithdrawUpdateReq;
import com.bill.portal.mall.finance.service.IMallBrokerageService;
import com.bill.portal.mall.finance.service.IMallUserExtractService;
import com.bill.portal.mall.finance.vo.WithdrawBalanceVo;
import com.bill.portal.mall.finance.vo.WithdrawConfigVo;
import com.bill.portal.mall.finance.vo.WithdrawVo;
import com.bill.portal.mall.user.entity.MallUser;
import com.bill.portal.mall.user.mapper.MallUserMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * 提现申请 Service 实现
 * <p>
 * 申请时原子扣减可提现佣金并写提现单 + 佣金扣减流水（status=5）；
 * 拒绝返还佣金并写增加流水；通过把原扣减流水 5→3。审核不接外部打款。
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class MallUserExtractServiceImpl extends ServiceImpl<MallUserExtractMapper, MallUserExtract>
        implements IMallUserExtractService {

    private static final String LINK_TYPE_ORDER = "order";
    private static final String LINK_TYPE_WITHDRAW = "withdraw";

    private static final int TYPE_ADD = 1;
    private static final int TYPE_SUB = 2;

    private static final int STATUS_COMPLETE = 3;
    private static final int STATUS_WITHDRAW = 5;

    private static final int EXTRACT_PENDING = 0;
    private static final int EXTRACT_APPROVED = 1;
    private static final int EXTRACT_REFUSED = -1;

    private static final DateTimeFormatter DATE_TIME_FORMATTER =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    private final MallUserMapper userMapper;
    private final MallUserBrokerageRecordMapper brokerageMapper;
    private final IMallBrokerageService brokerageService;
    private final IMallDistributionService distributionService;

    @Override
    public WithdrawConfigVo config(Long userId) {
        brokerageService.thawDueForCurrentTenant();
        MallUser user = requireUser(userId);
        DistributionConfigVo config = distributionService.getConfig();
        WithdrawConfigVo vo = new WithdrawConfigVo();
        vo.setBrokerageFuncStatus(config.getBrokerageFuncStatus());
        vo.setBrokeragePrice(user.getBrokeragePrice());
        vo.setMinExtractPrice(config.getUserExtractMinPrice());
        vo.setExtractBank(config.getUserExtractBank());
        return vo;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long apply(Long userId, WithdrawApplyReq req) {
        brokerageService.thawDueForCurrentTenant();
        DistributionConfigVo config = distributionService.getConfig();
        if (!Boolean.TRUE.equals(config.getBrokerageFuncStatus())) {
            throw new CheckedException("分销功能未开启");
        }
        BigDecimal minPrice = config.getUserExtractMinPrice() == null
                ? BigDecimal.ZERO : config.getUserExtractMinPrice();
        if (req.getExtractPrice().compareTo(minPrice) < 0) {
            throw new CheckedException("提现金额不能低于" + minPrice + "元");
        }
        validateAccount(req);
        MallUser user = requireUser(userId);
        if (user.getBrokeragePrice() == null
                || user.getBrokeragePrice().compareTo(req.getExtractPrice()) < 0) {
            throw new CheckedException("可提现佣金不足");
        }
        int rows = userMapper.update(null, Wrappers.<MallUser>lambdaUpdate()
                .setSql("brokerage_price = brokerage_price - " + req.getExtractPrice().toPlainString())
                .eq(MallUser::getId, userId)
                .ge(MallUser::getBrokeragePrice, req.getExtractPrice()));
        if (rows == 0) {
            throw new CheckedException("可提现佣金不足");
        }
        MallUser fresh = userMapper.selectById(userId);
        MallUserExtract extract = new MallUserExtract();
        extract.setUserId(userId);
        extract.setRealName(req.getRealName());
        extract.setExtractType(req.getExtractType());
        extract.setBankCode(req.getBankCode());
        extract.setBankName(req.getBankName());
        extract.setBankAddress(req.getBankAddress());
        extract.setAlipayCode(req.getAlipayCode());
        extract.setWechat(req.getWechat());
        extract.setQrcodeUrl(req.getQrcodeUrl());
        extract.setExtractPrice(req.getExtractPrice());
        extract.setBalance(fresh.getBrokeragePrice());
        extract.setMark(req.getMark());
        extract.setStatus(EXTRACT_PENDING);
        super.save(extract);

        MallUserBrokerageRecord record = new MallUserBrokerageRecord();
        record.setUserId(userId);
        record.setLinkId(String.valueOf(extract.getId()));
        record.setLinkType(LINK_TYPE_WITHDRAW);
        record.setType(TYPE_SUB);
        record.setTitle("提现申请");
        record.setPrice(req.getExtractPrice());
        record.setBalance(fresh.getBrokeragePrice());
        record.setMark("提现申请扣除佣金" + req.getExtractPrice());
        record.setStatus(STATUS_WITHDRAW);
        record.setUpdateTime(LocalDateTime.now());
        brokerageMapper.insert(record);
        return extract.getId();
    }

    @Override
    public IPage<WithdrawVo> page(Page<MallUserExtract> page, WithdrawPageQuery query) {
        brokerageService.thawDueForCurrentTenant();
        List<Long> userIds = resolveUserIds(query);
        if (userIds != null && userIds.isEmpty()) {
            Page<WithdrawVo> empty = new Page<>(page.getCurrent(), page.getSize(), 0);
            empty.setRecords(new ArrayList<>());
            return empty;
        }
        LambdaQueryWrapper<MallUserExtract> lqw = Wrappers.lambdaQuery();
        if (query.getStatus() != null) {
            lqw.eq(MallUserExtract::getStatus, query.getStatus());
        }
        if (StringUtils.hasText(query.getExtractType())) {
            lqw.eq(MallUserExtract::getExtractType, query.getExtractType());
        }
        if (userIds != null) {
            lqw.in(MallUserExtract::getUserId, userIds);
        }
        if (StringUtils.hasText(query.getKeywords())) {
            String keyword = query.getKeywords().trim();
            lqw.and(w -> w.like(MallUserExtract::getRealName, keyword)
                    .or().like(MallUserExtract::getBankCode, keyword)
                    .or().like(MallUserExtract::getBankName, keyword)
                    .or().like(MallUserExtract::getAlipayCode, keyword)
                    .or().like(MallUserExtract::getWechat, keyword)
                    .or().like(MallUserExtract::getFailMsg, keyword));
        }
        applyDateLimit(lqw, query.getDateLimit());
        lqw.orderByDesc(MallUserExtract::getCreateTime)
                .orderByDesc(MallUserExtract::getId);
        IPage<MallUserExtract> result = baseMapper.selectPage(page, lqw);

        Page<WithdrawVo> voPage = new Page<>(result.getCurrent(), result.getSize(), result.getTotal());
        if (result.getRecords().isEmpty()) {
            voPage.setRecords(new ArrayList<>());
            return voPage;
        }
        List<Long> extractUserIds = result.getRecords().stream()
                .map(MallUserExtract::getUserId).distinct().toList();
        Map<Long, MallUser> userMap = userMapper.selectBatchIds(extractUserIds).stream()
                .collect(Collectors.toMap(MallUser::getId, Function.identity()));
        voPage.setRecords(result.getRecords().stream().map(extract -> {
            WithdrawVo vo = new WithdrawVo();
            vo.setId(extract.getId());
            vo.setUserId(extract.getUserId());
            vo.setRealName(extract.getRealName());
            vo.setExtractType(extract.getExtractType());
            vo.setBankCode(extract.getBankCode());
            vo.setBankName(extract.getBankName());
            vo.setBankAddress(extract.getBankAddress());
            vo.setAlipayCode(extract.getAlipayCode());
            vo.setWechat(extract.getWechat());
            vo.setQrcodeUrl(extract.getQrcodeUrl());
            vo.setExtractPrice(extract.getExtractPrice());
            vo.setBalance(extract.getBalance());
            vo.setMark(extract.getMark());
            vo.setFailMsg(extract.getFailMsg());
            vo.setStatus(extract.getStatus());
            vo.setCreateTime(extract.getCreateTime());
            vo.setUpdateTime(extract.getUpdateTime());
            MallUser user = userMap.get(extract.getUserId());
            vo.setNickName(user == null ? "-" : user.getNickname());
            return vo;
        }).collect(Collectors.toList()));
        return voPage;
    }

    @Override
    public WithdrawBalanceVo balance(String dateLimit) {
        brokerageService.thawDueForCurrentTenant();
        LocalDateTime start = null;
        LocalDateTime end = null;
        if (StringUtils.hasText(dateLimit)) {
            String[] parts = dateLimit.split(",");
            if (parts.length < 2) {
                throw new CheckedException("时间格式有误");
            }
            start = parseStart(parts[0].trim());
            end = parseEnd(parts[1].trim());
        }
        LambdaQueryWrapper<MallUserExtract> withDrawnQuery = Wrappers.lambdaQuery();
        withDrawnQuery.eq(MallUserExtract::getStatus, EXTRACT_APPROVED);
        applyExtractRange(withDrawnQuery, start, end);
        BigDecimal withdrawn = sumExtract(withDrawnQuery);

        LambdaQueryWrapper<MallUserExtract> pendingQuery = Wrappers.lambdaQuery();
        pendingQuery.eq(MallUserExtract::getStatus, EXTRACT_PENDING);
        applyExtractRange(pendingQuery, start, end);
        BigDecimal toBeWithdrawn = sumExtract(pendingQuery);

        LambdaQueryWrapper<MallUserBrokerageRecord> commissionQuery = Wrappers.lambdaQuery();
        commissionQuery.eq(MallUserBrokerageRecord::getLinkType, LINK_TYPE_ORDER);
        commissionQuery.eq(MallUserBrokerageRecord::getType, TYPE_ADD);
        commissionQuery.eq(MallUserBrokerageRecord::getStatus, STATUS_COMPLETE);
        applyBrokerageRange(commissionQuery, start, end);
        BigDecimal commissionTotal = sumBrokerage(commissionQuery);

        LambdaQueryWrapper<MallUserBrokerageRecord> subQuery = Wrappers.lambdaQuery();
        subQuery.eq(MallUserBrokerageRecord::getType, TYPE_SUB);
        subQuery.eq(MallUserBrokerageRecord::getStatus, STATUS_COMPLETE);
        applyBrokerageRange(subQuery, start, end);
        BigDecimal subWithdraw = sumBrokerage(subQuery);

        WithdrawBalanceVo vo = new WithdrawBalanceVo();
        vo.setWithdrawn(withdrawn);
        vo.setToBeWithdrawn(toBeWithdrawn);
        vo.setCommissionTotal(commissionTotal);
        vo.setUnDrawn(commissionTotal.subtract(subWithdraw));
        return vo;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void update(Long id, WithdrawUpdateReq req) {
        MallUserExtract extract = requireExtract(id);
        if (Integer.valueOf(EXTRACT_APPROVED).equals(extract.getStatus())) {
            throw new CheckedException("已提现记录不能修改");
        }
        extract.setRealName(req.getRealName());
        extract.setBankCode(req.getBankCode());
        extract.setBankName(req.getBankName());
        extract.setBankAddress(req.getBankAddress());
        extract.setAlipayCode(req.getAlipayCode());
        extract.setWechat(req.getWechat());
        extract.setQrcodeUrl(req.getQrcodeUrl());
        extract.setMark(req.getMark());
        super.updateById(extract);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void audit(Long id, WithdrawAuditReq req) {
        if (req.getStatus() == null || (req.getStatus() != EXTRACT_APPROVED
                && req.getStatus() != EXTRACT_REFUSED)) {
            throw new CheckedException("审核结果有误");
        }
        MallUserExtract extract = requireExtract(id);
        if (!Integer.valueOf(EXTRACT_PENDING).equals(extract.getStatus())) {
            throw new CheckedException("提现申请已处理过");
        }
        LocalDateTime now = LocalDateTime.now();
        if (req.getStatus() == EXTRACT_APPROVED) {
            MallUserBrokerageRecord record = brokerageMapper.selectOne(
                    Wrappers.<MallUserBrokerageRecord>lambdaQuery()
                            .eq(MallUserBrokerageRecord::getLinkId, String.valueOf(id))
                            .eq(MallUserBrokerageRecord::getLinkType, LINK_TYPE_WITHDRAW)
                            .eq(MallUserBrokerageRecord::getType, TYPE_SUB)
                            .eq(MallUserBrokerageRecord::getStatus, STATUS_WITHDRAW)
                            .last("limit 1"), false);
            if (record == null) {
                throw new CheckedException("对应的佣金记录不存在");
            }
            int rows = baseMapper.update(null, Wrappers.<MallUserExtract>lambdaUpdate()
                    .set(MallUserExtract::getStatus, EXTRACT_APPROVED)
                    .set(MallUserExtract::getUpdateTime, now)
                    .eq(MallUserExtract::getId, id)
                    .eq(MallUserExtract::getStatus, EXTRACT_PENDING));
            if (rows == 0) {
                throw new CheckedException("提现申请已处理过");
            }
            brokerageMapper.update(null, Wrappers.<MallUserBrokerageRecord>lambdaUpdate()
                    .set(MallUserBrokerageRecord::getStatus, STATUS_COMPLETE)
                    .set(MallUserBrokerageRecord::getUpdateTime, now)
                    .eq(MallUserBrokerageRecord::getId, record.getId()));
            return;
        }

        if (!StringUtils.hasText(req.getReason())) {
            throw new CheckedException("驳回时请填写驳回原因");
        }
        int rows = baseMapper.update(null, Wrappers.<MallUserExtract>lambdaUpdate()
                .set(MallUserExtract::getStatus, EXTRACT_REFUSED)
                .set(MallUserExtract::getFailMsg, req.getReason())
                .set(MallUserExtract::getFailTime, now)
                .set(MallUserExtract::getUpdateTime, now)
                .eq(MallUserExtract::getId, id)
                .eq(MallUserExtract::getStatus, EXTRACT_PENDING));
        if (rows == 0) {
            throw new CheckedException("提现申请已处理过");
        }
        int userRows = userMapper.update(null, Wrappers.<MallUser>lambdaUpdate()
                .setSql("brokerage_price = brokerage_price + " + extract.getExtractPrice().toPlainString())
                .eq(MallUser::getId, extract.getUserId()));
        if (userRows == 0) {
            throw new CheckedException("提现用户不存在");
        }
        MallUser user = userMapper.selectById(extract.getUserId());
        MallUserBrokerageRecord record = new MallUserBrokerageRecord();
        record.setUserId(extract.getUserId());
        record.setLinkId(String.valueOf(extract.getId()));
        record.setLinkType(LINK_TYPE_WITHDRAW);
        record.setType(TYPE_ADD);
        record.setTitle("提现申请拒绝");
        record.setPrice(extract.getExtractPrice());
        record.setBalance(user.getBrokeragePrice());
        record.setMark("提现申请拒绝返还佣金" + extract.getExtractPrice());
        record.setStatus(STATUS_COMPLETE);
        record.setUpdateTime(now);
        brokerageMapper.insert(record);
    }

    private void validateAccount(WithdrawApplyReq req) {
        if (!StringUtils.hasText(req.getRealName())) {
            throw new CheckedException("请填写提现人姓名");
        }
        switch (req.getExtractType()) {
            case "bank" -> {
                if (!StringUtils.hasText(req.getBankCode())) {
                    throw new CheckedException("请填写银行卡号");
                }
                if (!StringUtils.hasText(req.getBankName())) {
                    throw new CheckedException("请填写开户行");
                }
            }
            case "alipay" -> {
                if (!StringUtils.hasText(req.getAlipayCode())) {
                    throw new CheckedException("请填写支付宝账号");
                }
            }
            case "weixin" -> {
                if (!StringUtils.hasText(req.getWechat())) {
                    throw new CheckedException("请填写微信号");
                }
            }
            default -> throw new CheckedException("提现方式有误");
        }
    }

    private MallUser requireUser(Long userId) {
        MallUser user = userMapper.selectById(userId);
        if (user == null) {
            throw new CheckedException("用户不存在");
        }
        return user;
    }

    private MallUserExtract requireExtract(Long id) {
        MallUserExtract extract = super.getById(id);
        if (extract == null) {
            throw new CheckedException("提现申请记录不存在");
        }
        return extract;
    }

    private BigDecimal sumExtract(LambdaQueryWrapper<MallUserExtract> lqw) {
        return baseMapper.selectList(lqw).stream()
                .map(MallUserExtract::getExtractPrice)
                .filter(java.util.Objects::nonNull)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    private BigDecimal sumBrokerage(LambdaQueryWrapper<MallUserBrokerageRecord> lqw) {
        return brokerageMapper.selectList(lqw).stream()
                .map(MallUserBrokerageRecord::getPrice)
                .filter(java.util.Objects::nonNull)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    private void applyExtractRange(LambdaQueryWrapper<MallUserExtract> lqw,
                                    LocalDateTime start, LocalDateTime end) {
        if (start == null || end == null) {
            return;
        }
        lqw.ge(MallUserExtract::getCreateTime, start)
                .le(MallUserExtract::getCreateTime, end);
    }

    private void applyBrokerageRange(LambdaQueryWrapper<MallUserBrokerageRecord> lqw,
                                     LocalDateTime start, LocalDateTime end) {
        if (start == null || end == null) {
            return;
        }
        lqw.ge(MallUserBrokerageRecord::getUpdateTime, start)
                .le(MallUserBrokerageRecord::getUpdateTime, end);
    }

    private void applyDateLimit(LambdaQueryWrapper<MallUserExtract> lqw, String dateLimit) {
        if (!StringUtils.hasText(dateLimit)) {
            return;
        }
        String[] parts = dateLimit.split(",");
        if (parts.length < 2) {
            throw new CheckedException("时间格式有误");
        }
        LocalDateTime start = parseStart(parts[0].trim());
        LocalDateTime end = parseEnd(parts[1].trim());
        if (start.isAfter(end)) {
            throw new CheckedException("开始时间不能大于结束时间");
        }
        lqw.ge(MallUserExtract::getCreateTime, start)
                .le(MallUserExtract::getCreateTime, end);
    }

    private LocalDateTime parseStart(String text) {
        try {
            return LocalDate.parse(text).atStartOfDay();
        } catch (DateTimeParseException ignored) {
            try {
                return LocalDateTime.parse(text, DATE_TIME_FORMATTER);
            } catch (DateTimeParseException e) {
                throw new CheckedException("时间格式有误");
            }
        }
    }

    private LocalDateTime parseEnd(String text) {
        try {
            return LocalDate.parse(text).atTime(LocalTime.MAX);
        } catch (DateTimeParseException ignored) {
            try {
                return LocalDateTime.parse(text, DATE_TIME_FORMATTER);
            } catch (DateTimeParseException e) {
                throw new CheckedException("时间格式有误");
            }
        }
    }

    private List<Long> resolveUserIds(WithdrawPageQuery query) {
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
}