package com.bill.portal.mall.decorate.req;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.io.Serializable;

/**
 * 装修主题单页更换请求：把另一个主题的同一页面复制到当前主题
 */
@Data
@Schema(description = "装修主题单页更换请求")
public class DecorateThemePageFromReq implements Serializable {

    private static final long serialVersionUID = 1L;

    @NotBlank(message = "页面类型不能为空")
    @Schema(description = "页面：home 商城首页，category 商品分类页，detail 商品详情页，user 个人中心页，theme 主题风格")
    private String type;

    @NotNull(message = "来源主题ID不能为空")
    @Min(value = 1, message = "来源主题ID不正确")
    @Schema(description = "来源主题ID")
    private Long sourceThemeId;
}
