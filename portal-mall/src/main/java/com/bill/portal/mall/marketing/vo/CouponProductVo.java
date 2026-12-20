package com.bill.portal.mall.marketing.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;

/**
 * 商品券关联的商品卡片（详情 / 复制回填用）
 */
@Data
@Schema(description = "商品券关联的商品卡片")
public class CouponProductVo implements Serializable {

    private static final long serialVersionUID = 1L;

    @Schema(description = "商品ID")
    private Long id;

    @Schema(description = "商品主图")
    private String image;

    @Schema(description = "商品名称")
    private String storeName;
}
