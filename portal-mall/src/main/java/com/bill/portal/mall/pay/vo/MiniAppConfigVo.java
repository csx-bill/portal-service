package com.bill.portal.mall.pay.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;

/**
 * 小程序配置（后台生效值）
 */
@Data
@Schema(description = "小程序配置")
public class MiniAppConfigVo implements Serializable {

    private static final long serialVersionUID = 1L;

    private String miniAppId;
    private String miniAppSecret;
    private Boolean subscribeEnabled;
    private String templateOrderPaid;
    private String templateOrderShipped;
    private String templateOrderRefund;
    private String templateGroupResult;
    private String miniprogramState;
}
