package com.bill.portal.mall.pay.req;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.io.Serializable;

/**
 * 小程序配置保存
 */
@Data
@Schema(description = "小程序配置保存")
public class MiniAppConfigSaveReq implements Serializable {

    private static final long serialVersionUID = 1L;

    @Size(max = 64, message = "AppID 最长 64 位")
    private String miniAppId;

    @Size(max = 128, message = "AppSecret 最长 128 位")
    private String miniAppSecret;

    private Boolean subscribeEnabled;

    @Size(max = 128, message = "订阅消息模板 ID 过长")
    private String templateOrderPaid;

    @Size(max = 128, message = "订阅消息模板 ID 过长")
    private String templateOrderShipped;

    @Size(max = 128, message = "订阅消息模板 ID 过长")
    private String templateOrderRefund;

    @Size(max = 128, message = "订阅消息模板 ID 过长")
    private String templateGroupResult;

    @Size(max = 32, message = "跳转版本过长")
    private String miniprogramState;
}
