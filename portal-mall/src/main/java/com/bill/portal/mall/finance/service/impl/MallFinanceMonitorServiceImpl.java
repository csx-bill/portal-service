package com.bill.portal.mall.finance.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.bill.portal.common.core.exception.CheckedException;
import com.bill.portal.mall.finance.req.FinanceMonitorQuery;
import com.bill.portal.mall.finance.service.IMallFinanceMonitorService;
import com.bill.portal.mall.finance.vo.FinanceMonitorVo;
import com.bill.portal.mall.user.entity.MallUser;
import com.bill.portal.mall.user.entity.MallUserBill;
import com.bill.portal.mall.user.mapper.MallUserBillMapper;
import com.bill.portal.mall.user.mapper.MallUserMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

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
 * 资金监控 Service 实现
 * <p>
 * 数据源为 mall_user_bill 的余额台账；明细类型按 title 精确匹配，收支方向由账单类型推导。
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class MallFinanceMonitorServiceImpl implements IMallFinanceMonitorService {

    private static final DateTimeFormatter DATE_TIME_FORMATTER =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    private final MallUserBillMapper billMapper;
    private final MallUserMapper userMapper;

    @Override
    public IPage<FinanceMonitorVo> page(Page<MallUserBill> page, FinanceMonitorQuery query) {
        List<Long> userIds = resolveUserIds(query);
        if (userIds != null && userIds.isEmpty()) {
            Page<FinanceMonitorVo> empty = new Page<>(page.getCurrent(), page.getSize(), 0);
            empty.setRecords(new ArrayList<>());
            return empty;
        }
        LambdaQueryWrapper<MallUserBill> lqw = Wrappers.lambdaQuery();
        lqw.eq(MallUserBill::getCategory, "money");
        if (StringUtils.hasText(query.getTitle())) {
            lqw.eq(MallUserBill::getTitle, titleText(query.getTitle()));
        }
        if (userIds != null) {
            lqw.in(MallUserBill::getUserId, userIds);
        }
        applyDateLimit(lqw, query.getDateLimit());
        lqw.orderByDesc(MallUserBill::getId);
        IPage<MallUserBill> result = billMapper.selectPage(page, lqw);

        Page<FinanceMonitorVo> voPage = new Page<>(result.getCurrent(), result.getSize(), result.getTotal());
        if (result.getRecords().isEmpty()) {
            voPage.setRecords(new ArrayList<>());
            return voPage;
        }
        List<Long> billUserIds = result.getRecords().stream()
                .map(MallUserBill::getUserId).distinct().toList();
        Map<Long, MallUser> userMap = userMapper.selectBatchIds(billUserIds).stream()
                .collect(Collectors.toMap(MallUser::getId, Function.identity()));
        voPage.setRecords(result.getRecords().stream().map(bill -> {
            FinanceMonitorVo vo = new FinanceMonitorVo();
            vo.setId(bill.getId());
            vo.setUserId(bill.getUserId());
            vo.setPm(pm(bill.getType()));
            vo.setNumber(bill.getPrice());
            vo.setTitle(bill.getTitle());
            vo.setMark(bill.getMark());
            vo.setCreateTime(bill.getCreateTime());
            MallUser user = userMap.get(bill.getUserId());
            vo.setNickname(user == null ? "-" : user.getNickname());
            return vo;
        }).collect(Collectors.toList()));
        return voPage;
    }

    private String titleText(String title) {
        return switch (title) {
            case "recharge" -> "充值支付";
            case "admin" -> "后台操作";
            case "productRefund" -> "商品退款";
            case "payProduct" -> "购买商品";
            case "transferIn" -> "佣金转余额";
            default -> throw new CheckedException("未知的明细类型");
        };
    }

    /**
     * 收支方向：支出 0，获得 1
     */
    private int pm(String type) {
        if (type == null) {
            return 1;
        }
        return switch (type) {
            case "pay_order", "system_sub", "pay_recharge_refund", "extract" -> 0;
            default -> 1;
        };
    }

    private void applyDateLimit(LambdaQueryWrapper<MallUserBill> lqw, String dateLimit) {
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
        lqw.ge(MallUserBill::getCreateTime, start);
        lqw.le(MallUserBill::getCreateTime, end);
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

    private List<Long> resolveUserIds(FinanceMonitorQuery query) {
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