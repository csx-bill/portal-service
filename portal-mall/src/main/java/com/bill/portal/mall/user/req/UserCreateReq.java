package com.bill.portal.mall.user.req;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.io.Serializable;

/**
 * 管理端新增商城用户（参考「新增 H5 用户」表单）
 */
@Data
@Schema(description = "新增商城用户")
public class UserCreateReq implements Serializable {

    private static final long serialVersionUID = 1L;

    @NotBlank(message = "请填写手机号")
    @Pattern(regexp = "^1\\d{10}$", message = "手机号格式不正确")
    @Schema(description = "手机号（同时作为登录账号）")
    private String phone;

    @Schema(description = "用户昵称，不填自动生成")
    private String nickname;

    @Schema(description = "真实姓名")
    private String realName;

    @NotBlank(message = "请填写密码")
    @Size(min = 6, max = 32, message = "密码长度须为 6-32 位")
    @Schema(description = "登录密码（BCrypt 存储）")
    private String password;

    @NotNull(message = "请选择是否为推广员")
    @Schema(description = "是否为推广员")
    private Boolean isPromoter;

    @NotNull(message = "请选择状态")
    @Schema(description = "状态：true 正常，false 禁止")
    private Boolean status;
}
