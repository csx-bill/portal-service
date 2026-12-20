package com.bill.portal.mall.marketing.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.bill.portal.common.core.model.BaseEntity;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 拼团成员
 */
@Data
@TableName("mall_combination_member")
@Schema(description = "拼团成员")
public class MallCombinationMember extends BaseEntity implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(type = IdType.ASSIGN_ID)
    private Long id;

    private Long teamId;

    private Long combinationId;

    private Long userId;

    private Long orderId;

    private Boolean isLeader;

    private Boolean paid;

    private LocalDateTime joinTime;

    private Long tenantId;
}