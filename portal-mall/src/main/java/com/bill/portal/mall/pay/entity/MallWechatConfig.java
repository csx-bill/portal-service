package com.bill.portal.mall.pay.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.bill.portal.common.core.model.BaseEntity;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;

/**
 * 商城微信配置（小程序登录 / 订阅消息 / 微信支付），按租户保存
 */
@Data
@TableName("mall_wechat_config")
@Schema(description = "商城微信配置")
public class MallWechatConfig extends BaseEntity implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(type = IdType.ASSIGN_ID)
    private Long id;

    // ===== 小程序配置 =====
    private String miniAppId;
    private String miniAppSecret;
    private Boolean subscribeEnabled;
    private String templateOrderPaid;
    private String templateOrderShipped;
    private String templateOrderRefund;
    private String templateGroupResult;
    private String miniprogramState;

    // ===== 支付配置 =====
    private Boolean payEnabled;
    private String mchId;
    private String apiV3Key;
    private String merchantSerialNo;
    private String privateKeyPath;
    private String platformCertPath;

    private Long tenantId;
}
