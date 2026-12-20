package com.bill.portal.mall.decorate.req;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;

/**
 * 装修主题列表查询
 */
@Data
@Schema(description = "装修主题列表查询")
public class DecorateThemePageQuery implements Serializable {

    private static final long serialVersionUID = 1L;

    @Schema(description = "类型：theme 商城主题（默认），micro 微页面")
    private String pageType;

    @Schema(description = "主题名称（模糊）")
    private String title;
}
