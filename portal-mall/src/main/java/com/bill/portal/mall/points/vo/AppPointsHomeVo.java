package com.bill.portal.mall.points.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;
import java.util.List;

/**
 * 小程序积分商城首页
 */
@Data
public class AppPointsHomeVo implements Serializable {

    private static final long serialVersionUID = 1L;

    private PointsRuleVo rule;

    private List<AppPointsGoodsVo> goods;
}