package com.bill.portal.mall.decorate.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.bill.portal.common.core.model.BaseEntity;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;

/**
 * 装修主题页面
 */
@Data
@TableName("mall_decorate_theme_page")
@Schema(description = "装修主题页面")
public class MallDecorateThemePage extends BaseEntity implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(type = IdType.ASSIGN_ID)
    @Schema(description = "主键ID")
    private Long id;

    @Schema(description = "主题ID")
    private Long themeId;

    @Schema(description = "页面：home 商城首页，category 商品分类页，detail 商品详情页，user 个人中心页，theme 主题风格")
    private String type;

    @Schema(description = "页面数据（JSON 原文）")
    private String data;

    @Schema(description = "页面封面")
    private String image;

    @Schema(description = "该页取自哪个主题：0 自行编辑，大于 0 为从该主题更换而来")
    private Long sourceThemeId;

    @Schema(description = "租户ID")
    private Long tenantId;
}
