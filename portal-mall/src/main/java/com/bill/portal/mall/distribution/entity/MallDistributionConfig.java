package com.bill.portal.mall.distribution.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.bill.portal.common.core.model.BaseEntity;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * 分销设置（单行/租户）
 * <p>
 * 键名与参考系统配置项一致；无行时由服务返回默认值
 * （启用、一级 10%、二级 5%、最低提现 3.5 元、银行四行、冻结 2 天、满 10 元自动成为分销员、
 * 气泡开、所有用户可绑定、收货后冻结）。
 */
@Data
@TableName(value = "mall_distribution_config")
@Schema(description = "分销设置")
public class MallDistributionConfig extends BaseEntity implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(type = IdType.ASSIGN_ID)
    @Schema(description = "主键ID")
    private Long id;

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

    @Schema(description = "租户ID")
    private Long tenantId;
}
