package com.bill.portal.mall.decorate.req;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.io.Serializable;

/**
 * 装修主题页面保存请求
 */
@Data
@Schema(description = "装修主题页面保存请求")
public class DecorateThemePageSaveReq implements Serializable {

    private static final long serialVersionUID = 1L;

    @Schema(description = "主题ID；不传表示新建主题并保存这一页（另存模版）")
    private Long id;

    @NotBlank(message = "页面类型不能为空")
    @Schema(description = "页面：home 商城首页，category 商品分类页，detail 商品详情页，user 个人中心页，theme 主题风格")
    private String type;

    @NotBlank(message = "页面数据不能为空")
    @Size(max = 4_000_000, message = "页面数据过大")
    @Schema(description = "页面数据（JSON 对象原文）")
    private String data;

    @Size(max = 100, message = "主题名称不能超过100个字符")
    @Schema(description = "新建主题时的主题名称")
    private String title;

    @Schema(description = "新建主题时的类型：theme 商城主题（默认），micro 微页面")
    private String pageType;

    @Schema(description = "新建主题时作为模板的主题ID：传了则先复制该主题的页面")
    private Long sourceThemeId;
}
