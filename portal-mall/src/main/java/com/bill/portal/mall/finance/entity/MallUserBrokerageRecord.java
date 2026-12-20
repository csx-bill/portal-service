package com.bill.portal.mall.finance.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.bill.portal.common.core.model.BaseEntity;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 佣金流水
 * <p>
 * linkType：order 订单、withdraw 提现、yue 佣金转余额；
 * type：1 增加，2 扣减；
 * status：1 创建，2 冻结，3 完成，4 失效（订单退款），5 提现申请。
 */
@Data
@TableName(value = "mall_user_brokerage_record")
@Schema(description = "佣金流水")
public class MallUserBrokerageRecord extends BaseEntity implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(type = IdType.ASSIGN_ID)
    @Schema(description = "主键ID")
    private Long id;

    @Schema(description = "用户ID（mall_user.id）")
    private Long userId;

    @Schema(description = "关联单号（订单号 / 提现ID）")
    private String linkId;

    @Schema(description = "关联类型：order 订单，withdraw 提现，yue 佣金转余额")
    private String linkType;

    @Schema(description = "变动类型：1 增加，2 扣减")
    private Integer type;

    @Schema(description = "变动标题")
    private String title;

    @Schema(description = "变动金额")
    private BigDecimal price;

    @Schema(description = "操作后的佣金余额快照")
    private BigDecimal balance;

    @Schema(description = "备注")
    private String mark;

    @Schema(description = "状态：1 创建，2 冻结，3 完成，4 失效，5 提现申请")
    private Integer status;

    @Schema(description = "冻结天数")
    private Integer frozenTime;

    @Schema(description = "解冻时间")
    private LocalDateTime thawTime;

    @Schema(description = "分销层级：1 一级，2 二级")
    private Integer brokerageLevel;

    @Schema(description = "租户ID")
    private Long tenantId;
}