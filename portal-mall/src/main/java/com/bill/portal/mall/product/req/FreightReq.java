package com.bill.portal.mall.product.req;

import com.bill.portal.mall.product.dto.FreightFreeItem;
import com.bill.portal.mall.product.dto.FreightRegionItem;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.io.Serializable;
import java.util.List;

/**
 * 运费模板新增/修改请求
 */
@Data
@Schema(description = "运费模板保存请求")
public class FreightReq implements Serializable {

    private static final long serialVersionUID = 1L;

    @NotBlank(message = "模板名称必须填写")
    @Size(max = 200, message = "模板名称不能超过200个字符")
    @Schema(description = "模板名称")
    private String name;

    @NotNull(message = "计费方式必须选择")
    @Min(value = 0, message = "计费方式选择区间 1(按件数)，2(按重量)，3(按体积)")
    @Max(value = 3, message = "计费方式选择区间 1(按件数)，2(按重量)，3(按体积)")
    @Schema(description = "计费方式：0 未选择，1 按件数，2 按重量，3 按体积")
    private Integer type;

    @NotNull(message = "指定包邮必须选择")
    @Min(value = 0, message = "未知的包邮类型")
    @Max(value = 2, message = "未知的包邮类型")
    @Schema(description = "包邮类型：0 全国包邮，1 部分包邮，2 自定义（不包邮）")
    private Integer appoint;

    @NotNull(message = "排序数字必须填写")
    @Min(value = 0, message = "排序范围为0~9999")
    @Max(value = 9999, message = "排序范围为0~9999")
    @Schema(description = "排序")
    private Integer sort;

    @Valid
    @Schema(description = "配送区域及运费，部分包邮、自定义模板时必传")
    private List<FreightRegionItem> shippingTemplatesRegionRequestList;

    @Valid
    @Schema(description = "包邮区域设置，自定义模板时有值传递")
    private List<FreightFreeItem> shippingTemplatesFreeRequestList;
}
