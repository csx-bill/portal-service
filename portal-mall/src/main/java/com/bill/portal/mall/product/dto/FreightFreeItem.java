package com.bill.portal.mall.product.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * 运费模板包邮规则项
 */
@Data
@Schema(description = "运费模板包邮规则项")
public class FreightFreeItem implements Serializable {

    private static final long serialVersionUID = 1L;

    @NotNull(message = "请选择城市")
    @Schema(description = "城市ID（只要最后一级城市ID），多个逗号分割。全国传 all 或 0")
    private String cityId;

    @Schema(description = "城市名称描述（JSON 数组字符串，每项为 [省, 市, 区, cityId] 的 JSON 字符串）")
    private String title;

    @DecimalMin(value = "0.1", message = "包邮不能低于0.1")
    @Schema(description = "包邮件数")
    private BigDecimal number;

    @NotNull(message = "请填写包邮金额")
    @DecimalMin(value = "0", message = "包邮金额不能低于0")
    @Schema(description = "包邮金额")
    private BigDecimal price;
}
