package com.bill.portal.mall.marketing.req;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;

/**
 * 拼团商品列表查询
 */
@Data
@Schema(description = "拼团商品列表查询")
public class CombinationPageQuery implements Serializable {

    private static final long serialVersionUID = 1L;

    @Schema(description = "关键字，匹配拼团名称")
    private String keywords;

    @Schema(description = "拼团状态：false 关闭，true 开启")
    private Boolean isShow;
}
