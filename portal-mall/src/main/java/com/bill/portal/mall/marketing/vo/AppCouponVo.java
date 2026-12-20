package com.bill.portal.mall.marketing.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 小程序可领取优惠券
 */
@Data
@Schema(description = "小程序可领取优惠券")
public class AppCouponVo implements Serializable {

    private static final long serialVersionUID = 1L;

    @Schema(description = "优惠券ID")
    private Long id;

    @Schema(description = "优惠券名称")
    private String name;

    @Schema(description = "面值")
    private BigDecimal money;

    @Schema(description = "最低消费，0 表示无门槛")
    private BigDecimal minPrice;

    @Schema(description = "使用类型：1 全场通用，2 商品券，3 品类券")
    private Integer useType;

    @Schema(description = "是否固定使用时间")
    private Boolean isFixedTime;

    @Schema(description = "固定使用开始时间")
    private LocalDateTime useStartTime;

    @Schema(description = "固定使用结束时间")
    private LocalDateTime useEndTime;

    @Schema(description = "领取后有效天数")
    private Integer day;

    @Schema(description = "是否限量")
    private Boolean isLimited;

    @Schema(description = "剩余数量")
    private Integer lastTotal;

    @Schema(description = "可领取开始时间")
    private LocalDateTime receiveStartTime;

    @Schema(description = "可领取结束时间，为空表示永久可领")
    private LocalDateTime receiveEndTime;

    @Schema(description = "当前用户是否已领取")
    private Boolean received;

    @Schema(description = "创建时间")
    private LocalDateTime createTime;
}