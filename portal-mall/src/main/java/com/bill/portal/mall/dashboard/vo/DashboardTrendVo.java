package com.bill.portal.mall.dashboard.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

/**
 * 后台数据看板趋势（按日）
 */
@Data
@Schema(description = "后台数据看板趋势")
public class DashboardTrendVo implements Serializable {

    private static final long serialVersionUID = 1L;

    private List<Item> items = new ArrayList<>();

    @Data
    @Schema(description = "趋势项")
    public static class Item implements Serializable {

        private static final long serialVersionUID = 1L;

        @Schema(description = "日期 yyyy-MM-dd")
        private String date;

        @Schema(description = "销售额")
        private BigDecimal sales = BigDecimal.ZERO;

        @Schema(description = "支付订单数")
        private Long orders = 0L;

        @Schema(description = "新增用户")
        private Long newUsers = 0L;
    }
}
