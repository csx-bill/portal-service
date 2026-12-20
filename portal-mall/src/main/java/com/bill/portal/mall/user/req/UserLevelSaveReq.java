package com.bill.portal.mall.user.req;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * 会员等级保存
 */
@Data
@Schema(description = "会员等级保存")
public class UserLevelSaveReq implements Serializable {

    private static final long serialVersionUID = 1L;

    @NotBlank(message = "等级名称不能为空")
    @Size(max = 50, message = "等级名称最长50字")
    private String name;

    @Min(value = 0, message = "成长值门槛不能小于0")
    private Integer growthThreshold;

    @Min(value = 1, message = "折扣最小为1")
    @Max(value = 100, message = "折扣最大为100")
    private Integer discount;

    @DecimalMin(value = "0", message = "积分倍率不能小于0")
    private BigDecimal pointsRate;

    @Size(max = 500, message = "权益说明最长500字")
    private String benefits;

    private Integer sort;

    private Boolean status;
}
