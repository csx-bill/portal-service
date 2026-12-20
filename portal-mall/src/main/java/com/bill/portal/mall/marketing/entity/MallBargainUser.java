package com.bill.portal.mall.marketing.entity;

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
 * 砍价发起记录
 */
@Data
@TableName("mall_bargain_user")
@Schema(description = "砍价发起记录")
public class MallBargainUser extends BaseEntity implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(type = IdType.ASSIGN_ID)
    private Long id;

    private Long bargainId;

    private Long userId;

    private BigDecimal startPrice;

    private BigDecimal currentPrice;

    private BigDecimal minPrice;

    private Integer peopleNum;

    private Integer helpCount;

    /** 0 进行中，1 已砍到底可购买，2 已下单，3 已失效 */
    private Integer status;

    private Long orderId;

    private LocalDateTime startTime;

    private LocalDateTime endTime;

    private Long tenantId;
}