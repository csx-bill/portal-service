package com.bill.portal.mall.marketing.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;
import java.util.List;

/**
 * 小程序拼团详情
 */
@Data
@Schema(description = "小程序拼团详情")
public class AppCombinationDetailVo implements Serializable {

    private static final long serialVersionUID = 1L;

    private AppCombinationVo combination;

    private List<AppCombinationSkuVo> skus;

    private String content;

    private List<AppCombinationTeamVo> teams;
}