package com.bill.portal.mall.user.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.bill.portal.common.core.model.BaseEntity;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * 用户资金/积分台账（资金操作的审计记录；余额变动、积分明细读本表）
 * <p>
 * category：money 余额，integral 积分；type：system_add 后台增加，system_sub 后台扣减，
 * pay_order 订单支付，pay_product_refund 商品退款；balance 为操作后的余额快照。
 */
@Data
@TableName(value = "mall_user_bill")
@Schema(description = "用户资金/积分台账")
public class MallUserBill extends BaseEntity implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(type = IdType.ASSIGN_ID)
    @Schema(description = "主键ID")
    private Long id;

    @Schema(description = "用户ID（mall_user.id）")
    private Long userId;

    @Schema(description = "类别：money 余额，integral 积分")
    private String category;

    @Schema(description = "类型：system_add 后台增加，system_sub 后台扣减")
    private String type;

    @Schema(description = "标题")
    private String title;

    @Schema(description = "变动数量")
    private BigDecimal price;

    @Schema(description = "操作后的余额快照")
    private BigDecimal balance;

    @Schema(description = "备注")
    private String mark;

    @Schema(description = "租户ID")
    private Long tenantId;
}
