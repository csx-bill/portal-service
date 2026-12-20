package com.bill.portal.mall.distribution.req;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * 分销设置保存（字段与默认值与参考产品一致）
 */
@Data
@Schema(description = "分销设置保存")
public class DistributionConfigReq implements Serializable {

    private static final long serialVersionUID = 1L;

    @NotNull(message = "请选择是否启用分销")
    @Schema(description = "分销启用：true 开启，false 关闭")
    private Boolean brokerageFuncStatus;

    @NotNull(message = "请填写满额分销最低金额")
    @Min(value = -1, message = "满额分销最低金额最小为 -1（关闭）")
    @Schema(description = "满额分销最低金额：-1 关闭自动成为分销员，≥0 时购买满额自动开通")
    private Integer storeBrokerageQuota;

    @NotNull(message = "请填写一级返佣比例")
    @Min(value = 0, message = "一级返佣比例不能小于0")
    @Max(value = 100, message = "一级返佣比例不能大于100")
    @Schema(description = "一级返佣比例（0-100，%）")
    private Integer storeBrokerageRatio;

    @NotNull(message = "请填写二级返佣比例")
    @Min(value = 0, message = "二级返佣比例不能小于0")
    @Max(value = 100, message = "二级返佣比例不能大于100")
    @Schema(description = "二级返佣比例（0-100，%）")
    private Integer storeBrokerageTwo;

    @NotNull(message = "请选择分销关系绑定")
    @Schema(description = "分销关系绑定：false 所有用户可绑定，true 仅新用户")
    private Boolean brokerageBindind;

    @NotNull(message = "请选择是否开启分销气泡")
    @Schema(description = "分销气泡：true 开启，false 关闭")
    private Boolean storeBrokerageIsBubble;

    @NotNull(message = "请填写提现最低金额")
    @DecimalMin(value = "0", message = "提现最低金额不能小于0")
    @Schema(description = "提现最低金额")
    private BigDecimal userExtractMinPrice;

    @Schema(description = "可提现银行，多行文本")
    private String userExtractBank;

    @NotNull(message = "请填写佣金冻结期")
    @Min(value = 0, message = "佣金冻结期不能小于0天")
    @Max(value = 30, message = "佣金冻结期不能大于30天")
    @Schema(description = "佣金冻结期（天，0-30）")
    private Integer extractTime;

    @NotBlank(message = "请选择开始冻结规则")
    @Pattern(regexp = "pay|receipt|complete", message = "开始冻结规则只能为 pay / receipt / complete")
    @Schema(description = "开始冻结规则：pay 订单支付后，receipt 订单收货后，complete 订单完成后")
    private String storeBrokerageShareNode;
}
