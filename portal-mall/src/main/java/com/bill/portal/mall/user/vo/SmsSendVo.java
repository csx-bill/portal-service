package com.bill.portal.mall.user.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;

/**
 * 发送验证码返回
 */
@Data
@Schema(description = "发送验证码返回")
public class SmsSendVo implements Serializable {

    private static final long serialVersionUID = 1L;

    @Schema(description = "mock 模式下直接返回的验证码；正式短信为空")
    private String mockCode;

    @Schema(description = "验证码有效期（秒）")
    private Integer expireSeconds = 300;
}
