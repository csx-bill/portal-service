package com.bill.portal.mall.decorate.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.bill.portal.common.core.model.BaseEntity;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;

/**
 * 装修主题
 */
@Data
@TableName(value = "mall_decorate_theme", autoResultMap = true)
@Schema(description = "装修主题")
public class MallDecorateTheme extends BaseEntity implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(type = IdType.ASSIGN_ID)
    @Schema(description = "主键ID")
    private Long id;

    @Schema(description = "主题名称")
    private String title;

    @Schema(description = "主题简介")
    private String info;

    @Schema(description = "类型：theme 商城主题，micro 微页面")
    private String pageType;

    @Schema(description = "是否使用中")
    private Boolean isUse;

    @Schema(description = "是否系统内置")
    private Boolean isDefault;

    @Schema(description = "租户ID")
    private Long tenantId;
}
