package com.bill.portal.mall.marketing.req;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;

/**
 * 营销活动规格名请求（秒杀 / 砍价 / 拼团共用）
 */
@Data
@Schema(description = "营销活动规格名")
public class MarketingAttrReq implements Serializable {

    private static final long serialVersionUID = 1L;

    @Schema(description = "规格名")
    private String attrName;

    @Schema(description = "规格值，多个逗号分隔")
    private String attrValues;

    @Schema(description = "是否显示规格图")
    private Boolean isShowImage;
}
