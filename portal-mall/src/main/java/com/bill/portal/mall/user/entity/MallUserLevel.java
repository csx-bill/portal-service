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
 * 会员等级规则
 */
@Data
@TableName("mall_user_level")
@Schema(description = "会员等级规则")
public class MallUserLevel extends BaseEntity implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(type = IdType.ASSIGN_ID)
    private Long id;

    private String name;

    /** 成长值门槛 */
    private Integer growthThreshold;

    /** 折扣百分比 1-100，100 为无折扣 */
    private Integer discount;

    /** 积分倍率 */
    private BigDecimal pointsRate;

    private String benefits;

    private Integer sort;

    /** 状态：true 启用 */
    private Boolean status;

    private Long tenantId;
}
