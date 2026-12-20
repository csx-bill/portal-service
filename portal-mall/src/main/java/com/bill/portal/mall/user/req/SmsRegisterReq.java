package com.bill.portal.mall.user.req;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.io.Serializable;

/**
 * 短信验证码注册请求
 */
@Data
@Schema(description = "短信验证码注册请求")
public class SmsRegisterReq implements Serializable {

    private static final long serialVersionUID = 1L;

    @NotBlank(message = "请输入手机号")
    @Pattern(regexp = "^1\\d{10}$", message = "请输入正确的手机号")
    @Schema(description = "手机号")
    private String phone;

    @NotBlank(message = "请输入验证码")
    @Schema(description = "短信验证码")
    private String code;

    @NotBlank(message = "请输入密码")
    @Size(min = 6, max = 32, message = "密码长度须在 6-32 位之间")
    @Schema(description = "登录密码")
    private String password;

    @Size(max = 32, message = "昵称最长 32 字")
    @Schema(description = "昵称")
    private String nickname;
}
