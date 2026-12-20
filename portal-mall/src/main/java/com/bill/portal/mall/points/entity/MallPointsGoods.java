package com.bill.portal.mall.points.entity;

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
 * 积分兑换商品
 */
@Data
@TableName("mall_points_goods")
@Schema(description = "积分兑换商品")
public class MallPointsGoods extends BaseEntity implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(type = IdType.ASSIGN_ID)
    private Long id;

    private Long productId;

    private Long skuId;

    private String productName;

    private String skuName;

    private String image;

    private Integer points;

    private BigDecimal cashPrice;

    private Integer stock;

    private Integer sold;

    private LocalDateTime startTime;

    private LocalDateTime endTime;

    private Integer limitPerUser;

    private Integer sort;

    private Boolean status;

    private Long tenantId;
}