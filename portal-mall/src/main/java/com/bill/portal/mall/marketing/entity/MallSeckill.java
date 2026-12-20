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
 * 秒杀商品（挂在某个时段下的活动商品）
 * <p>
 * price / cost / ot_price 取规格最低价一行；stock、quota、quota_show 为规格限量合计；
 * status：0 关闭，1 开启；开启中禁止修改与删除。活动详情富文本存本表 content。
 */
@Data
@TableName(value = "mall_seckill", autoResultMap = true)
@Schema(description = "秒杀商品")
public class MallSeckill extends BaseEntity implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(type = IdType.ASSIGN_ID)
    @Schema(description = "秒杀商品ID")
    private Long id;

    @Schema(description = "商品ID（mall_product.id）")
    private Long productId;

    @Schema(description = "推荐图")
    private String image;

    @TableField(typeHandler = Jackson3TypeHandler.class)
    @Schema(description = "轮播图列表")
    private List<String> images;

    @Schema(description = "活动标题（未删除记录中唯一）")
    private String title;

    @Schema(description = "简介")
    private String info;

    @Schema(description = "秒杀价（规格最低价）")
    private BigDecimal price;

    @Schema(description = "成本价")
    private BigDecimal cost;

    @Schema(description = "原价")
    private BigDecimal otPrice;

    @Schema(description = "排序")
    private Integer sort;

    @Schema(description = "库存（规格限量合计）")
    private Integer stock;

    @Schema(description = "销量")
    private Integer sales;

    @Schema(description = "单位名称")
    private String unitName;

    @Schema(description = "活动开始日期")
    private LocalDateTime startTime;

    @Schema(description = "活动结束日期")
    private LocalDateTime stopTime;

    @Schema(description = "秒杀状态：0 关闭，1 开启")
    private Integer status;

    @Schema(description = "每人当天参与次数")
    private Integer num;

    @Schema(description = "时段ID（mall_seckill_time.id）")
    private Long timeId;

    @Schema(description = "运费模板ID")
    private Long tempId;



    @Schema(description = "限购总数（随销量递减）")
    private Integer quota;

    @Schema(description = "限购总数显示（不随销量递减）")
    private Integer quotaShow;

    @Schema(description = "规格类型：false 单规格，true 多规格")
    private Boolean specType;

    @Schema(description = "活动详情（富文本）")
    private String content;

    @Schema(description = "租户ID")
    private Long tenantId;
}
