package com.bill.portal.mall.marketing.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.handlers.Jackson3TypeHandler;
import com.bill.portal.common.core.model.BaseEntity;
import com.bill.portal.mall.marketing.dto.FullReductionRule;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 满减活动
 */
@Data
@TableName(value = "mall_full_reduction", autoResultMap = true)
@Schema(description = "满减活动")
public class MallFullReduction extends BaseEntity implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(type = IdType.ASSIGN_ID)
    private Long id;

    private String name;

    /** 适用范围：1 全店，2 指定分类，3 指定商品 */
    private Integer scopeType;

    /** 范围 ID，逗号分隔 */
    private String scopeIds;

    @TableField(value = "rules_json", typeHandler = Jackson3TypeHandler.class)
    private List<FullReductionRule> rules;

    private LocalDateTime startTime;

    private LocalDateTime endTime;

    /** 状态：true 启用 */
    private Boolean status;

    private Integer sort;

    private Long tenantId;
}
