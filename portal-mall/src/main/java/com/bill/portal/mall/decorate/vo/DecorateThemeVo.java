package com.bill.portal.mall.decorate.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 装修主题（列表行）
 */
@Data
@Schema(description = "装修主题")
public class DecorateThemeVo implements Serializable {

    private static final long serialVersionUID = 1L;

    @Schema(description = "主题ID")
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

    @Schema(description = "封面（商城首页的页面封面）")
    private String coverImage;

    @Schema(description = "创建时间")
    private LocalDateTime createTime;

    @Schema(description = "更新时间")
    private LocalDateTime updateTime;
}
