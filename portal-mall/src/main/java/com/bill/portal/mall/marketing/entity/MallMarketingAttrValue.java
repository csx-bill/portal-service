package com.bill.portal.mall.marketing.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.handlers.Jackson3TypeHandler;
import com.bill.portal.common.core.model.BaseEntity;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.LinkedHashMap;

/**
 * 营销活动 SKU（秒杀 / 砍价 / 拼团共用）
 * <p>
 * suk 为主商品的规格值组合，详情时按它回连主商品规格；price / quota 为活动侧改价与限量；
 * min_price 仅砍价使用；version 供后续下单扣库存的乐观锁。
 */
@Data
@TableName(value = "mall_marketing_attr_value", autoResultMap = true)
@Schema(description = "营销活动SKU")
public class MallMarketingAttrValue extends BaseEntity implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(type = IdType.ASSIGN_ID)
    @Schema(description = "主键ID")
    private Long id;

    @Schema(description = "活动类型：1 秒杀，2 砍价，3 拼团")
    private Integer activityType;

    @Schema(description = "活动商品ID（对应活动表的 id）")
    private Long activityId;

    @Schema(description = "规格值组合，如 2XL|白色")
    private String suk;

    @Schema(description = "库存（创建时取主商品库存）")
    private Integer stock;

    @Schema(description = "销量")
    private Integer sales;

    @Schema(description = "活动价格")
    private BigDecimal price;

    @Schema(description = "规格图")
    private String image;

    @Schema(description = "成本价")
    private BigDecimal cost;

    @Schema(description = "商品编号")
    private String barCode;

    @Schema(description = "原价")
    private BigDecimal otPrice;

    @Schema(description = "重量")
    private BigDecimal weight;

    @Schema(description = "体积")
    private BigDecimal volume;

    @TableField(typeHandler = Jackson3TypeHandler.class)
    @Schema(description = "属性对应关系，如 { 尺码: 2XL, 颜色: 白色 }")
    private LinkedHashMap<String, String> attrValue;

    @Schema(description = "乐观锁版本号")
    private Integer version;

    @Schema(description = "是否默认规格")
    private Boolean isDefault;

    @Schema(description = "是否显示")
    private Boolean isShow;

    @Schema(description = "限量（活动侧，须不大于库存）")
    private Integer quota;

    @Schema(description = "限量显示")
    private Integer quotaShow;

    @Schema(description = "砍价最低价（仅砍价使用）")
    private BigDecimal minPrice;

    @Schema(description = "租户ID")
    private Long tenantId;
}
