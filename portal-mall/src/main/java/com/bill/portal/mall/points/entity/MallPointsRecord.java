package com.bill.portal.mall.points.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.bill.portal.common.core.model.BaseEntity;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * 积分兑换记录
 */
@Data
@TableName("mall_points_record")
@Schema(description = "积分兑换记录")
public class MallPointsRecord extends BaseEntity implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(type = IdType.ASSIGN_ID)
    private Long id;

    private Long orderId;

    private String orderNo;

    private Long userId;

    private Long goodsId;

    private String goodsName;

    private Integer pointsUsed;

    private BigDecimal cashPaid;

    private Integer num;

    private String status;

    private Long tenantId;
}