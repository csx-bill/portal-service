package com.bill.portal.mall.product.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.bill.portal.common.core.model.BaseEntity;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;

/**
 * 商品分类
 */
@Data
@TableName(value = "mall_category", autoResultMap = true)
@Schema(description = "商品分类")
public class MallCategory extends BaseEntity implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(type = IdType.ASSIGN_ID)
    @Schema(description = "主键ID")
    private Long id;

    @Schema(description = "父级ID，0 为一级分类")
    private Long pid;

    @Schema(description = "祖先路径，形如 /0/1/5/")
    private String path;

    @Schema(description = "分类名称")
    private String name;

    @Schema(description = "分类图标")
    private String icon;

    @Schema(description = "状态：true 正常，false 失效")
    private Boolean status;

    @Schema(description = "排序")
    private Integer sort;

    @Schema(description = "租户ID")
    private Long tenantId;
}
