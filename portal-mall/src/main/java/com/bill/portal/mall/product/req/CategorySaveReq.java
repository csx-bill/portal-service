package com.bill.portal.mall.product.req;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.io.Serializable;

/**
 * 商品分类新增/修改请求
 */
@Data
@Schema(description = "商品分类保存请求")
public class CategorySaveReq implements Serializable {

    private static final long serialVersionUID = 1L;

    @NotNull(message = "请选择父级分类")
    @Min(value = 0, message = "请选择父级分类")
    @Schema(description = "父级ID，0 为一级分类")
    private Long pid;

    @NotBlank(message = "分类名称必须填写")
    @Size(max = 50, message = "分类名称不能超过50个字符")
    @Schema(description = "分类名称")
    private String name;

    @Size(max = 255, message = "分类图标地址长度不能超过255个字符")
    @Schema(description = "分类图标")
    private String icon;

    @NotNull(message = "状态必须选择")
    @Schema(description = "状态：true 正常，false 失效")
    private Boolean status;

    @NotNull(message = "排序数字为空")
    @Schema(description = "排序")
    private Integer sort;
}
