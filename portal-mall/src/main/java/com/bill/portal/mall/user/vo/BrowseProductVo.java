package com.bill.portal.mall.user.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 浏览记录商品
 */
@Data
@Schema(description = "浏览记录商品")
public class BrowseProductVo implements Serializable {

    private static final long serialVersionUID = 1L;

    private Long id;

    private String image;

    private String storeName;

    private BigDecimal price;

    private BigDecimal otPrice;

    private Integer sales;

    private Integer stock;

    private String unitName;

    private LocalDateTime viewTime;
}
