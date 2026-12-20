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
import java.time.LocalDateTime;
import java.util.List;

/**
 * 砍价商品（单规格活动）
 * <p>
 * price 起始砍价金额、min_price 最低价，须满足 price - min_price ≥ peopleNum × 0.01（每人至少砍 1 分）；
 * status：false 关闭，true 开启；活动进行中（开启且在时间段内）禁止修改与删除。
 */
@Data
@TableName(value = "mall_bargain", autoResultMap = true)
@Schema(description = "砍价商品")
public class MallBargain extends BaseEntity implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(type = IdType.ASSIGN_ID)
    @Schema(description = "砍价商品ID")
    private Long id;

    @Schema(description = "商品ID（mall_product.id）")
    private Long productId;

    @Schema(description = "砍价活动名称")
    private String title;

    @Schema(description = "活动图片")
    private String image;

    @TableField(typeHandler = Jackson3TypeHandler.class)
    @Schema(description = "轮播图列表")
    private List<String> images;

    @Schema(description = "砍价商品名称")
    private String storeName;

    @Schema(description = "库存（取所选规格限量）")
    private Integer stock;

    @Schema(description = "销量")
    private Integer sales;

    @Schema(description = "单位名称")
    private String unitName;

    @Schema(description = "砍价起始金额（取所选规格）")
    private BigDecimal price;

    @Schema(description = "砍价最低价")
    private BigDecimal minPrice;

    @Schema(description = "单个活动每个用户发起砍价次数限制")
    private Integer num;

    @Schema(description = "帮砍次数（单个商品用户可以帮砍的次数）")
    private Integer bargainNum;

    @Schema(description = "帮助砍价好友人数（需多少人砍价成功）")
    private Integer peopleNum;

    @Schema(description = "砍价状态：false 关闭，true 开启")
    private Boolean status;

    @Schema(description = "砍价活动简介")
    private String info;

    @Schema(description = "成本价")
    private BigDecimal cost;

    @Schema(description = "排序")
    private Integer sort;

    @Schema(description = "运费模板ID")
    private Long tempId;



    @Schema(description = "限购总数")
    private Integer quota;

    @Schema(description = "限购总数显示")
    private Integer quotaShow;

    @Schema(description = "活动开始日期")
    private LocalDateTime startTime;

    @Schema(description = "活动结束日期")
    private LocalDateTime stopTime;

    @Schema(description = "砍价规则（富文本）")
    private String content;

    @Schema(description = "租户ID")
    private Long tenantId;
}
