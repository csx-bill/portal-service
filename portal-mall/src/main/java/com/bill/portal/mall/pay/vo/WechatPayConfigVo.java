package com.bill.portal.mall.pay.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;

/**
 * 微信支付配置（后台生效值）
 */
@Data
@Schema(description = "微信支付配置")
public class WechatPayConfigVo implements Serializable {

    private static final long serialVersionUID = 1L;

    private Boolean enabled;
    private String mchId;
    private String apiV3Key;
    private String merchantSerialNo;
    private String privateKeyPath;
    private String platformCertPath;
}
