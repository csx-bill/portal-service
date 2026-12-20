package com.bill.portal.mall.points.req;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * 积分规则保存
 */
@Data
public class PointsRuleSaveReq implements Serializable {

    private static final long serialVersionUID = 1L;

    @NotNull(message = "请选择购物送积分开关")
    private Boolean earnEnabled;

    @DecimalMin(value = "0", message = "积分比例不能小于0")
    private BigDecimal earnRate;

    @Min(value = 0, message = "有效期不能小于0")
    private Integer expiryDays;

    @NotNull(message = "请选择积分商城开关")
    private Boolean exchangeEnabled;

    @NotNull(message = "请选择是否允许积分+现金")
    private Boolean cashEnabled;

    @DecimalMin(value = "0", message = "运费不能小于0")
    private BigDecimal shippingFee;

    @Min(value = 0, message = "每日限兑不能小于0")
    private Integer dailyLimit;

    @Schema(description = "是否开启每日签到")
    private Boolean signEnabled;

    @Min(value = 0, message = "签到奖励积分不能小于0")
    @Schema(description = "每日签到奖励积分")
    private Integer signDailyPoints;

    @Schema(description = "是否开启下单积分抵扣")
    private Boolean deductEnabled;

    @Min(value = 1, message = "抵扣比例必须大于0")
    @Schema(description = "多少积分抵扣 1 元")
    private Integer deductRate;

    @Min(value = 0, message = "最高抵扣比例不能小于0")
    @Schema(description = "单笔订单最高抵扣比例（%）")
    private Integer deductMaxPercent;
}