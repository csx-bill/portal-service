package com.bill.portal.mall.product.req;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

import java.io.Serializable;

/**
 * 回复商品评论请求
 */
@Data
@Schema(description = "回复商品评论请求")
public class ProductReplyCommentReq implements Serializable {

    private static final long serialVersionUID = 1L;

    @NotBlank(message = "请填写评论内容")
    @Schema(description = "管理员回复内容")
    private String merchantReplyContent;
}
