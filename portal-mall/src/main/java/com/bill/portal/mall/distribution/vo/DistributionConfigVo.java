package com.bill.portal.mall.distribution.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * 分销设置视图（无行时返回参考默认值）
 */
@Data
@Schema(description = "分销设置")
public class DistributionConfigVo implements Serializable {

    private static final long serialVersionUID = 1L;

    @Schema(description = "分销启用：true 开启，false 关闭")
    private Boolean brokerageFuncStatus;

    @Schema(description = "满额分销最低金额：-1 关闭自动成为分销员，≥0 时购买满额自动开通")
    private Integer storeBrokerageQuota;

    @Schema(description = "一级返佣比例（0-100，%）")
    private Integer storeBrokerageRatio;

    @Schema(description = "二级返佣比例（0-100，%）")
    private Integer storeBrokerageTwo;

    @Schema(description = "分销关系绑定：false 所有用户可绑定，true 仅新用户")
    private Boolean brokerageBindind;

    @Schema(description = "分销气泡：true 开启，false 关闭")
    private Boolean storeBrokerageIsBubble;

    @Schema(description = "提现最低金额")
    private BigDecimal userExtractMinPrice;

    @Schema(description = "可提现银行，多行文本")
    private String userExtractBank;

    @Schema(description = "佣金冻结期（天，0-30）")
    private Integer extractTime;

    @Schema(description = "开始冻结规则：pay 订单支付后，receipt 订单收货后，complete 订单完成后")
    private String storeBrokerageShareNode;
}
