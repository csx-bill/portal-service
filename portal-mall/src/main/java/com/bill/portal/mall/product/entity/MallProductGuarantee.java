package com.bill.portal.mall.product.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.bill.portal.common.core.model.BaseEntity;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;

/**
 * 商品保障服务
 */
@Data
@TableName(value = "mall_product_guarantee", autoResultMap = true)
@Schema(description = "商品保障服务")
public class MallProductGuarantee extends BaseEntity implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(type = IdType.ASSIGN_ID)
    @Schema(description = "主键ID")
    private Long id;

    @Schema(description = "保障条款名称")
    private String name;

    @Schema(description = "图标")
    private String icon;

    @Schema(description = "条款内容")
    private String content;

    @Schema(description = "排序")
    private Integer sort;

    @Schema(description = "显示状态")
    private Boolean isShow;

    @Schema(description = "租户ID")
    private Long tenantId;
}
