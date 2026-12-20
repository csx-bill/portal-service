package com.bill.portal.mall.order.logistics;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

/**
 * 物流轨迹查询配置（application.yml → mall.logistics）
 */
@Data
@Configuration
@ConfigurationProperties(prefix = "mall.logistics")
public class MallLogisticsProperties {

    /** 通道：mock / kuaidi100 */
    private String provider = "mock";

    private boolean mockEnabled = false;

    /** 快递100 授权 key */
    private String key = "";

    /** 快递100 customer */
    private String customer = "";

    /** 查询接口地址 */
    private String endpoint = "https://poll.kuaidi100.com/poll/query.do";
}
