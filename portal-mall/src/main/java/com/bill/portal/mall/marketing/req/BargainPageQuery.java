package com.bill.portal.mall.marketing.req;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;

/**
 * 砍价商品列表查询
 */
@Data
@Schema(description = "砍价商品列表查询")
public class BargainPageQuery implements Serializable {

    private static final long serialVersionUID = 1L;

    @Schema(description = "关键字，匹配活动名称 / 商品名称")
    private String keywords;

    @Schema(description = "砍价状态：false 关闭，true 开启")
    private Boolean status;
}
