package com.bill.portal.mall.product.req;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.io.Serializable;

/**
 * 商品保障服务新增/修改请求
 */
@Data
@Schema(description = "商品保障服务保存请求")
public class ProductGuaranteeReq implements Serializable {

    private static final long serialVersionUID = 1L;

    @Schema(description = "保障条款ID，新增时不填，修改时必传")
    private Long id;

    @NotBlank(message = "保障条款名称不能为空")
    @Size(max = 100, message = "保障条款名称不能超过100个字符")
    @Schema(description = "保障条款名称")
    private String name;

    @NotBlank(message = "图标不能为空")
    @Schema(description = "图标")
    private String icon;

    @NotBlank(message = "条款内容不能为空")
    @Size(max = 100, message = "条款内容不能超过100个字符")
    @Schema(description = "条款内容")
    private String content;

    @NotNull(message = "排序不能为空")
    @Min(value = 0, message = "排序的范围为0-999")
    @Max(value = 999, message = "排序的范围为0-999")
    @Schema(description = "排序")
    private Integer sort;

    @Schema(description = "显示状态")
    private Boolean isShow;
}
