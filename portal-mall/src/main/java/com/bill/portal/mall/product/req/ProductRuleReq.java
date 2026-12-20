package com.bill.portal.mall.product.req;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.io.Serializable;

/**
 * 商品规格模板新增/修改请求
 */
@Data
@Schema(description = "商品规格模板保存请求")
public class ProductRuleReq implements Serializable {

    private static final long serialVersionUID = 1L;

    @Schema(description = "规则id|修改时必传")
    private Long id;

    @NotBlank(message = "规格名称不能为空")
    @Size(max = 32, message = "规格名称长度不能超过32个字符")
    @Schema(description = "规格名称")
    private String ruleName;

    @NotBlank(message = "规格值不能为空")
    @Schema(description = "规格值【JSON字符串】 [{\"detail\": [\"string\"],\"title\": \"string\"}]")
    private String ruleValue;
}
