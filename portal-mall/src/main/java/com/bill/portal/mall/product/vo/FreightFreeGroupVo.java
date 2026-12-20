package com.bill.portal.mall.product.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * 运费模板包邮规则分组
 */
@Data
@Schema(description = "运费模板包邮规则分组")
public class FreightFreeGroupVo implements Serializable {

    private static final long serialVersionUID = 1L;

    @Schema(description = "城市名称描述，多个英文逗号拼接")
    private String title;

    @Schema(description = "包邮件数")
    private BigDecimal number;

    @Schema(description = "包邮金额")
    private BigDecimal price;
}
