package com.bill.portal.mall.marketing.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Map;

/**
 * 小程序秒杀活动 SKU
 */
@Data
@Schema(description = "小程序秒杀活动SKU")
public class AppSeckillSkuVo implements Serializable {

    private static final long serialVersionUID = 1L;

    @Schema(description = "秒杀活动SKU ID，下单时传 seckillSkuId")
    private Long id;

    @Schema(description = "规格值组合")
    private String suk;

    @Schema(description = "秒杀价")
    private BigDecimal price;

    @Schema(description = "剩余库存")
    private Integer stock;

    @Schema(description = "剩余限量")
    private Integer quota;

    @Schema(description = "限量显示总数")
    private Integer quotaShow;

    @Schema(description = "已售数量")
    private Integer sales;

    @Schema(description = "规格图")
    private String image;

    @Schema(description = "属性对应关系")
    private Map<String, String> attrValue;

    @Schema(description = "是否默认规格")
    private Boolean isDefault;

    @Schema(description = "是否显示")
    private Boolean isShow;
}