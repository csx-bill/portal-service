package com.bill.portal.mall.product.req;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;

/**
 * 商品评论列表查询
 */
@Data
@Schema(description = "商品评论列表查询")
public class ProductReplyPageQuery implements Serializable {

    private static final long serialVersionUID = 1L;

    @Schema(description = "用户名称（模糊）")
    private String nickname;

    @Schema(description = "商品名称（模糊）")
    private String productSearch;

    @Schema(description = "是否已回复")
    private Boolean isReply;

    @Schema(description = "时间区间：yyyy-MM-dd,yyyy-MM-dd")
    private String dateLimit;
}
