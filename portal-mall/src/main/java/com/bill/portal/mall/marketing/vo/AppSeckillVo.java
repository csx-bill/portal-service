package com.bill.portal.mall.marketing.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 小程序秒杀活动商品
 */
@Data
@Schema(description = "小程序秒杀活动商品")
public class AppSeckillVo implements Serializable {

    private static final long serialVersionUID = 1L;

    @Schema(description = "秒杀活动ID")
    private Long id;

    @Schema(description = "商品ID")
    private Long productId;

    @Schema(description = "活动标题")
    private String title;

    @Schema(description = "活动图片")
    private String image;

    @Schema(description = "秒杀价")
    private BigDecimal price;

    @Schema(description = "原价")
    private BigDecimal otPrice;

    @Schema(description = "已售数量")
    private Integer sales;

    @Schema(description = "剩余活动库存")
    private Integer stock;

    @Schema(description = "剩余限量")
    private Integer quota;

    @Schema(description = "限量显示总数")
    private Integer quotaShow;

    @Schema(description = "抢购进度百分比 0-100")
    private Integer progress;

    @Schema(description = "状态：ongoing 抢购中，upcoming 即将开始，ended 已结束")
    private String state;

    @Schema(description = "时段ID")
    private Long timeId;

    @Schema(description = "时段名称")
    private String sessionName;

    @Schema(description = "本场开始时间")
    private LocalDateTime sessionStart;

    @Schema(description = "本场结束时间")
    private LocalDateTime sessionEnd;

    @Schema(description = "活动开始日期")
    private LocalDateTime startTime;

    @Schema(description = "活动结束日期")
    private LocalDateTime stopTime;

    @Schema(description = "是否多规格")
    private Boolean specType;
}