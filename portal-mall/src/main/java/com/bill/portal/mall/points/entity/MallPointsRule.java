package com.bill.portal.mall.points.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.bill.portal.common.core.model.BaseEntity;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * 积分规则（租户级单行）
 */
@Data
@TableName("mall_points_rule")
@Schema(description = "积分规则")
public class MallPointsRule extends BaseEntity implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(type = IdType.ASSIGN_ID)
    private Long id;

    private Boolean earnEnabled;

    private BigDecimal earnRate;

    private Integer expiryDays;

    private Boolean exchangeEnabled;

    private Boolean cashEnabled;

    private BigDecimal shippingFee;

    private Integer dailyLimit;

    /** 是否开启每日签到 */
    private Boolean signEnabled;

    /** 每日签到奖励积分 */
    private Integer signDailyPoints;

    /** 是否开启下单积分抵扣 */
    private Boolean deductEnabled;

    /** 多少积分抵扣 1 元 */
    private Integer deductRate;

    /** 单笔订单最高抵扣比例（%） */
    private Integer deductMaxPercent;

    private Long tenantId;
}