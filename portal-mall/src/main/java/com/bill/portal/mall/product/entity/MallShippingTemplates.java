package com.bill.portal.mall.product.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.bill.portal.common.core.model.BaseEntity;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;

/**
 * 运费模板
 * <p>
 * type 计费方式：1 按件数，2 按重量，3 按体积；appoint 包邮类型：0 全国包邮，1 部分包邮，2 不包邮
 */
@Data
@TableName(value = "mall_shipping_templates", autoResultMap = true)
@Schema(description = "运费模板")
public class MallShippingTemplates extends BaseEntity implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(type = IdType.ASSIGN_ID)
    @Schema(description = "主键ID")
    private Long id;

    @Schema(description = "模板名称")
    private String name;

    @Schema(description = "计费方式：1 按件数，2 按重量，3 按体积")
    private Integer type;

    @Schema(description = "包邮类型：0 全国包邮，1 部分包邮，2 不包邮")
    private Integer appoint;

    @Schema(description = "排序")
    private Integer sort;

    @Schema(description = "租户ID")
    private Long tenantId;
}
