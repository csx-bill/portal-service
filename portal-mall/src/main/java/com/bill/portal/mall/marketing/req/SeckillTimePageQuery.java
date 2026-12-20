package com.bill.portal.mall.marketing.req;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;

/**
 * 秒杀时段列表查询
 */
@Data
@Schema(description = "秒杀时段列表查询")
public class SeckillTimePageQuery implements Serializable {

    private static final long serialVersionUID = 1L;

    @Schema(description = "时段名称，模糊匹配")
    private String name;

    @Schema(description = "状态：false 关闭，true 开启")
    private Boolean status;
}
