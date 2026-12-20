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
 * 拼团团
 */
@Data
@TableName("mall_combination_team")
@Schema(description = "拼团团")
public class MallCombinationTeam extends BaseEntity implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(type = IdType.ASSIGN_ID)
    private Long id;

    private Long combinationId;

    private Long leaderUserId;

    private Integer people;

    private Integer joinedCount;

    /** 0 拼团中，1 已成团，2 拼团失败 */
    private Integer status;

    private LocalDateTime expireTime;

    private LocalDateTime successTime;

    private Long tenantId;
}