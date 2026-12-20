package com.bill.portal.mall.points.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * 积分规则
 */
@Data
public class PointsRuleVo implements Serializable {

    private static final long serialVersionUID = 1L;

    private Boolean earnEnabled;

    private BigDecimal earnRate;

    private Integer expiryDays;

    private Boolean exchangeEnabled;

    private Boolean cashEnabled;

    private BigDecimal shippingFee;

    private Integer dailyLimit;

    private Boolean signEnabled;

    private Integer signDailyPoints;

    private Boolean deductEnabled;

    private Integer deductRate;

    private Integer deductMaxPercent;
}