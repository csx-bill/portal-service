package com.bill.portal.mall.user.req;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * 资金操作：余额与积分至少操作一项；加减均写台账（mall_user_bill）
 */
@Data
@Schema(description = "资金操作")
public class UserFundsReq implements Serializable {

    private static final long serialVersionUID = 1L;

    @Min(value = 1, message = "余额操作类型只能为 1 增加 / 2 扣减")
    @Max(value = 2, message = "余额操作类型只能为 1 增加 / 2 扣减")
    @Schema(description = "余额操作类型：1 增加，2 扣减（不操作余额时可不传）")
    private Integer moneyType;

    @DecimalMin(value = "0.01", message = "余额操作数量必须大于0")
    @Schema(description = "余额操作数量")
    private BigDecimal money;

    @Min(value = 1, message = "积分操作类型只能为 1 增加 / 2 扣减")
    @Max(value = 2, message = "积分操作类型只能为 1 增加 / 2 扣减")
    @Schema(description = "积分操作类型：1 增加，2 扣减（不操作积分时可不传）")
    private Integer integralType;

    @Min(value = 1, message = "积分操作数量必须大于0")
    @Schema(description = "积分操作数量")
    private Integer integral;
}
