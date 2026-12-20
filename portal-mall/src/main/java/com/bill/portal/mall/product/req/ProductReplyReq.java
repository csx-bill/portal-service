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
 * 商品评论（虚拟评论）新增请求
 */
@Data
@Schema(description = "商品评价新增请求")
public class ProductReplyReq implements Serializable {

    private static final long serialVersionUID = 1L;

    @NotNull(message = "请选择商品")
    @Min(value = 1, message = "请选择商品")
    @Schema(description = "商品id")
    private Long productId;

    @NotNull(message = "商品分数为1-5")
    @Min(value = 1, message = "商品分数为1-5")
    @Max(value = 5, message = "商品分数为1-5")
    @Schema(description = "商品分数")
    private Integer productScore;

    @NotNull(message = "服务分数为1-5")
    @Min(value = 1, message = "服务分数为1-5")
    @Max(value = 5, message = "服务分数为1-5")
    @Schema(description = "服务分数")
    private Integer serviceScore;

    @NotBlank(message = "请填写评论内容")
    @Size(max = 512, message = "评论内容长度不能超过512个字符")
    @Schema(description = "评论内容")
    private String comment;

    @Schema(description = "评论图片")
    private List<String> pics;

    @Schema(description = "评论人头像 [虚拟评论参数]")
    private String avatar;

    @Schema(description = "评论人昵称 [虚拟评论参数]")
    private String nickname;

    @Schema(description = "商品规格属性值，多规格时用英文逗号拼接")
    private String sku;

    @Schema(description = "评论时间 [虚拟评论参数]，格式: yyyy-MM-dd HH:mm:ss")
    private String createTime;
}
