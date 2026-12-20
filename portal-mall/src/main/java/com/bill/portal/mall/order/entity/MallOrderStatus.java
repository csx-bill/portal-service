package com.bill.portal.mall.order.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.bill.portal.common.core.model.BaseEntity;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;

/**
 * 订单操作记录
 */
@Data
@TableName(value = "mall_order_status")
@Schema(description = "订单操作记录")
public class MallOrderStatus extends BaseEntity implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(type = IdType.ASSIGN_ID)
    @Schema(description = "主键ID")
    private Long id;

    @Schema(description = "订单ID（mall_order.id）")
    private Long orderId;

    @Schema(description = "操作类型（pay_success / express / delivery / delivery_fictitious / refund_price / refund_refuse / apply_refund / order_edit / cancel 等）")
    private String changeType;

    @Schema(description = "操作备注")
    private String changeMessage;

    @Schema(description = "租户ID")
    private Long tenantId;
}
