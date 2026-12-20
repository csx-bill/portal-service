package com.bill.portal.mall.user.req;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.io.Serializable;

/**
 * 用户标签保存（新增 / 修改）
 */
@Data
@Schema(description = "用户标签保存")
public class UserTagReq implements Serializable {

    private static final long serialVersionUID = 1L;

    @NotBlank(message = "请填写标签名称")
    @Size(max = 64, message = "标签名称最长 64 字")
    @Schema(description = "标签名称")
    private String name;
}
