package com.bill.portal.mall.decorate.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 小程序装修页面
 */
@Data
@Schema(description = "小程序装修页面")
public class AppDecoratePageVo implements Serializable {

    private static final long serialVersionUID = 1L;

    @Schema(description = "主题名称（微页面标题）")
    private String title;

    @Schema(description = "主题ID")
    private Long themeId;

    @Schema(description = "主题颜色")
    private String themeColor;

    @Schema(description = "渐变颜色")
    private String gradientColor;

    @Schema(description = "辅助颜色")
    private String subColor;

    @Schema(description = "页面：home / category / detail / user")
    private String type;

    @Schema(description = "页面数据（JSON 对象原文）")
    private String data;

    @Schema(description = "上次修改时间")
    private LocalDateTime updateTime;
}