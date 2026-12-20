package com.bill.portal.mall.user.req;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.Data;

import java.io.Serializable;

/**
 * 发送短信验证码请求
 */
@Data
@Schema(description = "发送短信验证码请求")
public class SmsSendReq implements Serializable {

    private static final long serialVersionUID = 1L;

    @NotBlank(message = "请输入手机号")
    @Pattern(regexp = "^1\\d{10}$", message = "请输入正确的手机号")
    @Schema(description = "手机号")
    private String phone;

    /** login 登录 / register 注册 / reset 找回密码 */
    @Schema(description = "场景：login / register / reset")
    private String scene;
}
