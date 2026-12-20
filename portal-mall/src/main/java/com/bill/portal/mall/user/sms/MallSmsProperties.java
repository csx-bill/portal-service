package com.bill.portal.mall.user.sms;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

/**
 * 短信通道配置（application.yml → mall.sms）
 */
@Data
@Configuration
@ConfigurationProperties(prefix = "mall.sms")
public class MallSmsProperties {

    /** 短信通道：mock / aliyun */
    private String provider = "mock";

    /** 兼容旧配置：是否 mock 直接回传验证码 */
    private boolean mockEnabled = false;

    /** 阿里云 AccessKeyId */
    private String accessKeyId = "";

    /** 阿里云 AccessKeySecret */
    private String accessKeySecret = "";

    /** 短信签名名称 */
    private String signName = "";

    /** 短信模板 Code */
    private String templateCode = "";

    /** 模板变量名，默认 code */
    private String templateParamName = "code";

    /** 阿里云区域 */
    private String regionId = "cn-hangzhou";

    /** 阿里云短信接口地址 */
    private String endpoint = "https://dysmsapi.aliyuncs.com";

    public boolean isMock() {
        return mockEnabled || "mock".equalsIgnoreCase(provider);
    }
}
