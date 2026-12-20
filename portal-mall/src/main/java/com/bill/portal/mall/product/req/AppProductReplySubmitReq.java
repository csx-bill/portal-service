package com.bill.portal.mall.product.req;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.io.Serializable;
import java.util.List;

/**
 * C 端订单商品评价
 */
@Data
@Schema(description = "C 端订单商品评价")
public class AppProductReplySubmitReq implements Serializable {

    private static final long serialVersionUID = 1L;

    @NotBlank(message = "订单号不能为空")
    @Schema(description = "订单号")
    private String orderNo;

    @NotNull(message = "商品ID不能为空")
    @Schema(description = "商品ID")
    private Long productId;

    @NotNull(message = "请选择商品评分")
    @Min(value = 1, message = "商品评分最低1分")
    @Max(value = 5, message = "商品评分最高5分")
    @Schema(description = "商品评分 1-5")
    private Integer productScore;

    @NotNull(message = "请选择服务评分")
    @Min(value = 1, message = "服务评分最低1分")
    @Max(value = 5, message = "服务评分最高5分")
    @Schema(description = "服务评分 1-5")
    private Integer serviceScore;

    @Size(max = 500, message = "评价内容最多500字")
    @Schema(description = "评价内容")
    private String comment;

    @Size(max = 6, message = "评价图片最多6张")
    @Schema(description = "评价图片")
    private List<String> pics;
}
