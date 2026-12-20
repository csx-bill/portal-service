package com.bill.portal.mall.decorate.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 装修主题的一个页面
 */
@Data
@Schema(description = "装修主题的一个页面")
public class DecorateThemePageVo implements Serializable {

    private static final long serialVersionUID = 1L;

    @Schema(description = "主题ID")
    private Long themeId;

    @Schema(description = "页面：home 商城首页，category 商品分类页，detail 商品详情页，user 个人中心页，theme 主题风格")
    private String type;

    @Schema(description = "页面数据（JSON 对象原文）")
    private String data;

    @Schema(description = "页面封面")
    private String image;

    @Schema(description = "该页取自哪个主题：0 自行编辑，大于 0 为从该主题更换而来")
    private Long sourceThemeId;

    @Schema(description = "上次修改时间")
    private LocalDateTime updateTime;
}
