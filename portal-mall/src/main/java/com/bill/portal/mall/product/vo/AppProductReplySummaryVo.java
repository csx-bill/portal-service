package com.bill.portal.mall.product.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

/**
 * 小程序商品评论汇总：评价数、好评率与最新评论
 */
@Data
@Schema(description = "小程序商品评论汇总")
public class AppProductReplySummaryVo implements Serializable {

    private static final long serialVersionUID = 1L;

    @Schema(description = "评价总数")
    private Long total = 0L;

    @Schema(description = "好评率（百分比，保留一位小数）")
    private Double goodRate = 0D;

    @Schema(description = "最新评论")
    private List<AppProductReplyVo> list = new ArrayList<>();
}
