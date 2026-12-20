package com.bill.portal.mall.user.req;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.io.Serializable;

/**
 * 管理端重置商城用户密码（BCrypt 重写）
 */
@Data
@Schema(description = "重置密码")
public class UserPasswordReq implements Serializable {

    private static final long serialVersionUID = 1L;

    @NotBlank(message = "请填写新密码")
    @Size(min = 6, max = 32, message = "密码长度须为 6-32 位")
    @Schema(description = "新密码")
    private String password;
}
