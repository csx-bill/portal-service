package com.bill.portal.mall.decorate.req;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.io.Serializable;

/**
 * 装修主题页面封面保存请求
 */
@Data
@Schema(description = "装修主题页面封面保存请求")
public class DecorateThemePageImageReq implements Serializable {

    private static final long serialVersionUID = 1L;

    @NotBlank(message = "页面类型不能为空")
    @Schema(description = "页面：home 商城首页，category 商品分类页，detail 商品详情页，user 个人中心页")
    private String type;

    @Size(max = 500, message = "封面地址长度不能超过500")
    @Schema(description = "封面图片地址，传空表示清除封面")
    private String image;
}
