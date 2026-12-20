package com.bill.portal.mall.pay.req;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.io.Serializable;

/**
 * 微信支付配置保存
 */
@Data
@Schema(description = "微信支付配置保存")
public class WechatPayConfigSaveReq implements Serializable {

    private static final long serialVersionUID = 1L;

    private Boolean enabled;

    @Size(max = 64, message = "商户号最长 64 位")
    private String mchId;

    @Size(max = 128, message = "APIv3 密钥最长 128 位")
    private String apiV3Key;

    @Size(max = 128, message = "证书序列号最长 128 位")
    private String merchantSerialNo;

    @Size(max = 500, message = "证书路径过长")
    private String privateKeyPath;

    @Size(max = 500, message = "证书路径过长")
    private String platformCertPath;
}
