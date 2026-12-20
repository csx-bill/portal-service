package com.bill.portal.mall.marketing.req;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;

/**
 * 秒杀商品列表查询
 */
@Data
@Schema(description = "秒杀商品列表查询")
public class SeckillPageQuery implements Serializable {

    private static final long serialVersionUID = 1L;

    @Schema(description = "关键字，匹配商品标题")
    private String keywords;

    @Schema(description = "时段ID")
    private Long timeId;

    @Schema(description = "秒杀状态：0 关闭，1 开启")
    private Integer status;
}
