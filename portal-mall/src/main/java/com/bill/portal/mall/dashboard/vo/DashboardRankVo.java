package com.bill.portal.mall.dashboard.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * 商品销量排行
 */
@Data
@Schema(description = "商品销量排行")
public class DashboardRankVo implements Serializable {

    private static final long serialVersionUID = 1L;

    @Schema(description = "商品ID")
    private Long productId;

    @Schema(description = "商品名称")
    private String productName;

    @Schema(description = "商品图片")
    private String image;

    @Schema(description = "销量（件）")
    private Long sales = 0L;

    @Schema(description = "销售额")
    private BigDecimal amount = BigDecimal.ZERO;
}
