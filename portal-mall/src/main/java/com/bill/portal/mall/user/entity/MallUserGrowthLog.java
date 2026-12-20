package com.bill.portal.mall.user.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.bill.portal.common.core.model.BaseEntity;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;

/**
 * 用户成长值流水
 */
@Data
@TableName("mall_user_growth_log")
@Schema(description = "用户成长值流水")
public class MallUserGrowthLog extends BaseEntity implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(type = IdType.ASSIGN_ID)
    private Long id;

    private Long userId;

    private Integer changeValue;

    private Integer balance;

    private String type;

    private Long orderId;

    private String remark;

    private Long tenantId;
}
