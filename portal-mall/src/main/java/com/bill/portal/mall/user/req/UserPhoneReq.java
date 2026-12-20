package com.bill.portal.mall.user.req;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.Data;

import java.io.Serializable;

/**
 * 管理端修改商城用户手机号（phone 与 account 同步）
 */
@Data
@Schema(description = "修改手机号")
public class UserPhoneReq implements Serializable {

    private static final long serialVersionUID = 1L;

    @NotBlank(message = "请填写新手机号")
    @Pattern(regexp = "^1\\d{10}$", message = "手机号格式不正确")
    @Schema(description = "新手机号")
    private String phone;
}
