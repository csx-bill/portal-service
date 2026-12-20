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
 * 拼团商品
 * <p>
 * is_show 即开关；price / ot_price / cost 取规格最低价一行；stock 为规格库存合计、quota 为限量合计；
 * 活动结束时间必须晚于当前时间；开启中且在活动期内禁止删除。
 */
@Data
@TableName(value = "mall_combination", autoResultMap = true)
@Schema(description = "拼团商品")
public class MallCombination extends BaseEntity implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(type = IdType.ASSIGN_ID)
    @Schema(description = "拼团商品ID")
    private Long id;

    @Schema(description = "商品ID（mall_product.id）")
    private Long productId;

    @Schema(description = "推荐图")
    private String image;

    @TableField(typeHandler = Jackson3TypeHandler.class)
    @Schema(description = "轮播图列表")
    private List<String> images;

    @Schema(description = "拼团名称")
    private String title;

    @Schema(description = "参团人数")
    private Integer people;

    @Schema(description = "简介")
    private String info;

    @Schema(description = "拼团价（规格最低价）")
    private BigDecimal price;

    @Schema(description = "原价")
    private BigDecimal otPrice;

    @Schema(description = "成本价")
    private BigDecimal cost;

    @Schema(description = "排序")
    private Integer sort;

    @Schema(description = "销量")
    private Integer sales;

    @Schema(description = "库存（规格库存合计）")
    private Integer stock;

    @Schema(description = "商品状态：false 关闭，true 开启")
    private Boolean isShow;

    @Schema(description = "活动开始日期")
    private LocalDateTime startTime;

    @Schema(description = "活动结束日期")
    private LocalDateTime stopTime;

    @Schema(description = "拼团时效（小时），超时未成团判定失败")
    private Integer effectiveTime;

    @Schema(description = "单位名称")
    private String unitName;

    @Schema(description = "运费模板ID")
    private Long tempId;



    @Schema(description = "活动期内每人最多参与次数")
    private Integer num;

    @Schema(description = "单次购买数量限制")
    private Integer onceNum;

    @Schema(description = "虚拟成团补齐人数")
    private Integer virtualRation;

    @Schema(description = "限购总数")
    private Integer quota;

    @Schema(description = "限购总数显示")
    private Integer quotaShow;

    @Schema(description = "规格类型：false 单规格，true 多规格")
    private Boolean specType;

    @Schema(description = "活动详情（富文本）")
    private String content;

    @Schema(description = "租户ID")
    private Long tenantId;
}
