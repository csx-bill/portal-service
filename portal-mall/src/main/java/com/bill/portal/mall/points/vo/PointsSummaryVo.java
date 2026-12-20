package com.bill.portal.mall.points.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;

/**
 * 当前用户积分概况
 */
@Data
public class PointsSummaryVo implements Serializable {

    private static final long serialVersionUID = 1L;

    private Integer integral;

    private PointsRuleVo rule;
}