package com.bill.portal.mall.decorate.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 当前使用的商城主题（附四个页面与主题风格）
 */
@Data
@Schema(description = "当前使用的商城主题")
public class DecorateUsingThemeVo implements Serializable {

    private static final long serialVersionUID = 1L;

    @Schema(description = "主题ID")
    private Long id;

    @Schema(description = "主题名称")
    private String title;

    @Schema(description = "主题简介")
    private String info;

    @Schema(description = "主题颜色")
    private String themeColor;

    @Schema(description = "渐变颜色")
    private String gradientColor;

    @Schema(description = "辅助颜色")
    private String subColor;

    @Schema(description = "是否有页面是从别的主题更换来的（混搭使用中）")
    private Boolean confuse;

    @Schema(description = "四个页面：商城首页 / 商品分类页 / 商品详情页 / 个人中心页")
    private List<PageInfo> pages;

    /**
     * 主题里的一个页面
     */
    @Data
    @Schema(description = "主题里的一个页面")
    public static class PageInfo implements Serializable {

        private static final long serialVersionUID = 1L;

        @Schema(description = "页面：home 商城首页，category 商品分类页，detail 商品详情页，user 个人中心页")
        private String type;

        @Schema(description = "该页所属的主题名称：自行编辑时为本主题，更换来的页面为来源主题")
        private String title;

        @Schema(description = "页面封面")
        private String image;

        @Schema(description = "该页取自哪个主题：0 自行编辑，大于 0 为从该主题更换而来")
        private Long sourceThemeId;

        @Schema(description = "上次修改时间")
        private LocalDateTime updateTime;
    }
}
