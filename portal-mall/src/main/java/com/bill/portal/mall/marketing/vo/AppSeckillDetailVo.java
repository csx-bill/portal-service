package com.bill.portal.mall.marketing.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;
import java.util.List;

/**
 * 小程序秒杀活动详情
 */
@Data
@Schema(description = "小程序秒杀活动详情")
public class AppSeckillDetailVo implements Serializable {

    private static final long serialVersionUID = 1L;

    @Schema(description = "活动商品")
    private AppSeckillVo seckill;

    @Schema(description = "活动 SKU")
    private List<AppSeckillSkuVo> skus;

    @Schema(description = "活动详情富文本")
    private String content;
}