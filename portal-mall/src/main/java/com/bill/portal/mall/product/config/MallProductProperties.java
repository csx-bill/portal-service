package com.bill.portal.mall.product.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

/**
 * 商城商品配置（application.yml → mall.product）
 */
@Data
@Configuration
@ConfigurationProperties(prefix = "mall.product")
public class MallProductProperties {

    /**
     * 警戒库存阈值：库存 ≤ 该值的商品进入「警戒库存」页签（默认 20）
     */
    private int stockWarning = 20;
}
