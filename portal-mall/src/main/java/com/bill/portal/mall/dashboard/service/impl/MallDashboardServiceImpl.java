package com.bill.portal.mall.dashboard.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.bill.portal.mall.dashboard.service.IMallDashboardService;
import com.bill.portal.mall.dashboard.vo.DashboardRankVo;
import com.bill.portal.mall.dashboard.vo.DashboardSummaryVo;
import com.bill.portal.mall.dashboard.vo.DashboardTrendVo;
import com.bill.portal.mall.order.entity.MallOrder;
import com.bill.portal.mall.order.entity.MallOrderInfo;
import com.bill.portal.mall.order.mapper.MallOrderInfoMapper;
import com.bill.portal.mall.order.mapper.MallOrderMapper;
import com.bill.portal.mall.product.entity.MallProduct;
import com.bill.portal.mall.product.mapper.MallProductMapper;
import com.bill.portal.mall.user.entity.MallUser;
import com.bill.portal.mall.user.mapper.MallUserMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 后台数据看板 Service 实现
 * <p>
 * 销售额统计口径：已支付且未退款的订单（refund_status != 2）。
 */
@Service
@RequiredArgsConstructor
public class MallDashboardServiceImpl implements IMallDashboardService {

    private static final DateTimeFormatter DAY_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd");

    private final MallOrderMapper orderMapper;
    private final MallOrderInfoMapper orderInfoMapper;
    private final MallUserMapper userMapper;
    private final MallProductMapper productMapper;

    @Override
    public DashboardSummaryVo summary() {
        DashboardSummaryVo vo = new DashboardSummaryVo();
        LocalDateTime todayStart = LocalDate.now().atStartOfDay();
        LocalDateTime todayEnd = todayStart.plusDays(1);

        // 今日支付订单
        List<MallOrder> todayPaid = orderMapper.selectList(Wrappers.<MallOrder>lambdaQuery()
                .select(MallOrder::getPayPrice, MallOrder::getRefundStatus)
                .eq(MallOrder::getPaid, true)
                .ge(MallOrder::getPayTime, todayStart)
                .lt(MallOrder::getPayTime, todayEnd));
        BigDecimal todaySales = BigDecimal.ZERO;
        long todayPaidOrders = 0;
        for (MallOrder order : todayPaid) {
            if (isRefunded(order)) {
                continue;
            }
            todaySales = todaySales.add(nullToZero(order.getPayPrice()));
            todayPaidOrders++;
        }
        vo.setTodaySales(todaySales);
        vo.setTodayPaidOrders(todayPaidOrders);

        vo.setTodayOrders(orderMapper.selectCount(Wrappers.<MallOrder>lambdaQuery()
                .ge(MallOrder::getCreateTime, todayStart)
                .lt(MallOrder::getCreateTime, todayEnd)));
        vo.setTodayNewUsers(userMapper.selectCount(Wrappers.<MallUser>lambdaQuery()
                .ge(MallUser::getCreateTime, todayStart)
                .lt(MallUser::getCreateTime, todayEnd)));

        // 累计口径：已支付且未退款
        QueryWrapper<MallOrder> totalWrapper = new QueryWrapper<>();
        totalWrapper.select("IFNULL(SUM(pay_price), 0) AS total_sales, COUNT(*) AS paid_count")
                .eq("paid", true)
                .and(w -> w.isNull("refund_status").or().ne("refund_status", 2));
        List<Map<String, Object>> totalMaps = orderMapper.selectMaps(totalWrapper);
        if (!totalMaps.isEmpty()) {
            Map<String, Object> row = totalMaps.get(0);
            vo.setTotalSales(toDecimal(valueOf(row, "total_sales")));
            vo.setTotalPaidOrders(toLong(valueOf(row, "paid_count")));
        }
        BigDecimal avg = vo.getTotalPaidOrders() == null || vo.getTotalPaidOrders() <= 0
                ? BigDecimal.ZERO
                : vo.getTotalSales().divide(BigDecimal.valueOf(vo.getTotalPaidOrders()), 2, RoundingMode.HALF_UP);
        vo.setAvgOrderPrice(avg);

        vo.setTotalOrders(orderMapper.selectCount(null));
        vo.setTotalUsers(userMapper.selectCount(null));
        vo.setPendingShip(orderMapper.selectCount(Wrappers.<MallOrder>lambdaQuery()
                .eq(MallOrder::getPaid, true)
                .eq(MallOrder::getStatus, 0)
                .and(w -> w.isNull(MallOrder::getRefundStatus)
                        .or().notIn(MallOrder::getRefundStatus, 2, 3))));
        vo.setPendingRefund(orderMapper.selectCount(Wrappers.<MallOrder>lambdaQuery()
                .in(MallOrder::getRefundStatus, 1, 4, 5)));
        vo.setTotalProducts(productMapper.selectCount(Wrappers.<MallProduct>lambdaQuery()
                .eq(MallProduct::getIsShow, true)));
        vo.setLowStockProducts(productMapper.selectCount(Wrappers.<MallProduct>lambdaQuery()
                .eq(MallProduct::getIsShow, true)
                .le(MallProduct::getStock, 10)));
        return vo;
    }

    @Override
    public DashboardTrendVo trend(int days) {
        int range = Math.max(1, Math.min(days, 30));
        LocalDate today = LocalDate.now();
        LocalDate startDate = today.minusDays(range - 1L);
        LocalDateTime start = startDate.atStartOfDay();
        LocalDateTime end = today.plusDays(1).atStartOfDay();

        Map<String, DashboardTrendVo.Item> itemMap = new LinkedHashMap<>();
        for (int i = 0; i < range; i++) {
            LocalDate date = startDate.plusDays(i);
            DashboardTrendVo.Item item = new DashboardTrendVo.Item();
            item.setDate(date.format(DAY_FORMATTER));
            itemMap.put(item.getDate(), item);
        }

        List<MallOrder> orders = orderMapper.selectList(Wrappers.<MallOrder>lambdaQuery()
                .select(MallOrder::getPayPrice, MallOrder::getPayTime, MallOrder::getRefundStatus)
                .eq(MallOrder::getPaid, true)
                .ge(MallOrder::getPayTime, start)
                .lt(MallOrder::getPayTime, end));
        for (MallOrder order : orders) {
            if (isRefunded(order) || order.getPayTime() == null) {
                continue;
            }
            String key = order.getPayTime().toLocalDate().format(DAY_FORMATTER);
            DashboardTrendVo.Item item = itemMap.get(key);
            if (item == null) {
                continue;
            }
            item.setSales(item.getSales().add(nullToZero(order.getPayPrice())));
            item.setOrders(item.getOrders() + 1);
        }

        List<MallUser> users = userMapper.selectList(Wrappers.<MallUser>lambdaQuery()
                .select(MallUser::getCreateTime)
                .ge(MallUser::getCreateTime, start)
                .lt(MallUser::getCreateTime, end));
        for (MallUser user : users) {
            if (user.getCreateTime() == null) {
                continue;
            }
            String key = user.getCreateTime().toLocalDate().format(DAY_FORMATTER);
            DashboardTrendVo.Item item = itemMap.get(key);
            if (item != null) {
                item.setNewUsers(item.getNewUsers() + 1);
            }
        }

        DashboardTrendVo vo = new DashboardTrendVo();
        vo.setItems(new ArrayList<>(itemMap.values()));
        return vo;
    }

    @Override
    public List<DashboardRankVo> productRank(int limit) {
        int size = Math.max(1, Math.min(limit, 50));
        List<MallOrder> orders = orderMapper.selectList(Wrappers.<MallOrder>lambdaQuery()
                .select(MallOrder::getId)
                .eq(MallOrder::getPaid, true)
                .and(w -> w.isNull(MallOrder::getRefundStatus).or().ne(MallOrder::getRefundStatus, 2)));
        if (orders.isEmpty()) {
            return new ArrayList<>();
        }
        List<Long> orderIds = orders.stream().map(MallOrder::getId).toList();
        List<MallOrderInfo> infos = orderInfoMapper.selectList(Wrappers.<MallOrderInfo>lambdaQuery()
                .in(MallOrderInfo::getOrderId, orderIds));
        Map<Long, DashboardRankVo> rankMap = new HashMap<>();
        for (MallOrderInfo info : infos) {
            if (info.getProductId() == null) {
                continue;
            }
            DashboardRankVo vo = rankMap.computeIfAbsent(info.getProductId(), key -> {
                DashboardRankVo item = new DashboardRankVo();
                item.setProductId(info.getProductId());
                item.setProductName(info.getProductName());
                item.setImage(info.getImage());
                return item;
            });
            int num = info.getPayNum() == null ? 0 : info.getPayNum();
            BigDecimal price = nullToZero(info.getPrice());
            vo.setSales(vo.getSales() + num);
            vo.setAmount(vo.getAmount().add(price.multiply(BigDecimal.valueOf(num))));
        }
        List<DashboardRankVo> result = new ArrayList<>(rankMap.values());
        result.sort((a, b) -> {
            int bySales = Long.compare(b.getSales(), a.getSales());
            if (bySales != 0) {
                return bySales;
            }
            return b.getAmount().compareTo(a.getAmount());
        });
        return result.size() > size ? new ArrayList<>(result.subList(0, size)) : result;
    }

    private boolean isRefunded(MallOrder order) {
        return Integer.valueOf(2).equals(order.getRefundStatus());
    }

    private BigDecimal nullToZero(BigDecimal value) {
        return value == null ? BigDecimal.ZERO : value;
    }

    private Object valueOf(Map<String, Object> row, String key) {
        if (row == null) {
            return null;
        }
        if (row.containsKey(key)) {
            return row.get(key);
        }
        for (Map.Entry<String, Object> entry : row.entrySet()) {
            if (entry.getKey().equalsIgnoreCase(key)) {
                return entry.getValue();
            }
        }
        return null;
    }

    private BigDecimal toDecimal(Object value) {
        if (value == null) {
            return BigDecimal.ZERO;
        }
        if (value instanceof BigDecimal decimal) {
            return decimal;
        }
        return new BigDecimal(value.toString());
    }

    private Long toLong(Object value) {
        if (value == null) {
            return 0L;
        }
        if (value instanceof Number number) {
            return number.longValue();
        }
        return Long.parseLong(value.toString());
    }
}
