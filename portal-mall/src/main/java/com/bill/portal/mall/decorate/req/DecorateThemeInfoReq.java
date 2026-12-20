package com.bill.portal.mall.decorate.req;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.io.Serializable;

/**
 * 装修主题名称、简介修改请求
 */
@Data
@Schema(description = "装修主题名称、简介修改请求")
public class DecorateThemeInfoReq implements Serializable {

    private static final long serialVersionUID = 1L;

    @NotBlank(message = "主题名称不能为空")
    @Size(max = 100, message = "主题名称不能超过100个字符")
    @Schema(description = "主题名称")
    private String title;

    @Size(max = 255, message = "主题简介不能超过255个字符")
    @Schema(description = "主题简介")
    private String info;
}
