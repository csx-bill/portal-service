package com.bill.portal.mall.order.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.bill.portal.common.core.model.BaseEntity;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 订单
 * <p>
 * paid 与 status 相互独立：支付只置 paid/payTime/payType，不改变 status；
 * status：0 待发货（已付），1 待收货，2 已收货待评价，3 已完成；
 * refundStatus：0 未退款，1 申请中，2 已退款，3 退款中；
 * isDel 为用户删除标记，isSystemDel 为后台删除标记（后台删除须用户先删）。
 */
@Data
@TableName(value = "mall_order")
@Schema(description = "订单")
public class MallOrder extends BaseEntity implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(type = IdType.ASSIGN_ID)
    @Schema(description = "订单ID")
    private Long id;

    @Schema(description = "订单号")
    private String orderNo;

    @Schema(description = "用户ID（mall_user.id）")
    private Long userId;

    @Schema(description = "收货人姓名")
    private String realName;

    @Schema(description = "收货人电话")
    private String userPhone;

    @Schema(description = "收货地址（省市区 + 详址拼接）")
    private String userAddress;

    @Schema(description = "订单商品总数")
    private Integer totalNum;

    @Schema(description = "商品总价")
    private BigDecimal proTotalPrice;

    @Schema(description = "订单总价（商品总价 + 运费）")
    private BigDecimal totalPrice;

    @Schema(description = "邮费")
    private BigDecimal totalPostage;

    @Schema(description = "支付邮费")
    private BigDecimal payPostage;

    @Schema(description = "实际支付金额")
    private BigDecimal payPrice;

    @Schema(description = "用户优惠券ID（mall_coupon_user.id）")
    private Long couponId;

    @Schema(description = "优惠券抵扣金额")
    private BigDecimal couponPrice;

    @Schema(description = "满减活动ID")
    private Long fullReductionId;

    @Schema(description = "满减活动名称")
    private String fullReductionName;

    @Schema(description = "满减优惠金额")
    private BigDecimal fullReductionPrice;

    @Schema(description = "秒杀活动ID（mall_seckill.id）")
    private Long seckillId;

    @Schema(description = "秒杀活动SKU ID（mall_marketing_attr_value.id）")
    private Long seckillSkuId;

    @Schema(description = "砍价活动ID（mall_bargain.id）")
    private Long bargainId;

    @Schema(description = "砍价发起记录ID（mall_bargain_user.id）")
    private Long bargainUserId;

    @Schema(description = "砍价活动SKU ID（mall_marketing_attr_value.id）")
    private Long bargainSkuId;

    @Schema(description = "拼团活动ID（mall_combination.id）")
    private Long combinationId;

    @Schema(description = "拼团活动SKU ID（mall_marketing_attr_value.id）")
    private Long combinationSkuId;

    @Schema(description = "拼团团ID（mall_combination_team.id）")
    private Long teamId;

    @Schema(description = "订单类型：0 普通，1 积分兑换")
    private Integer orderType;

    @Schema(description = "消耗积分")
    private Integer pointsUsed;

    @Schema(description = "下单使用积分抵扣的积分数")
    private Integer pointsDeduct;

    @Schema(description = "积分抵扣金额")
    private BigDecimal pointsDeductPrice;

    @Schema(description = "积分兑换商品ID")
    private Long pointsGoodsId;

    @Schema(description = "是否已支付")
    private Boolean paid;

    @Schema(description = "支付时间")
    private LocalDateTime payTime;

    @Schema(description = "支付方式：yue 余额（weixin 预留）")
    private String payType;

    @Schema(description = "支付渠道：yue 余额")
    private String payChannel;

    @Schema(description = "订单状态：0 待发货，1 待收货，2 已收货待评价，3 已完成")
    private Integer status;

    @Schema(description = "退款状态：0 未退款，1 申请中，2 已退款，3 退款中，4 待退货，5 待收货")
    private Integer refundStatus;

    @Schema(description = "退款类型：1 仅退款，2 退货退款")
    private Integer refundType;

    @Schema(description = "申请退款金额")
    private BigDecimal refundApplyAmount;

    @Schema(description = "申请退款商品明细 JSON（按订单项 / 数量部分退款）")
    private String refundItemsJson;

    @Schema(description = "前台退款原因")
    private String refundReasonWap;

    @Schema(description = "退款用户说明")
    private String refundReasonWapExplain;

    @Schema(description = "退款凭证图片，多个逗号分隔")
    private String refundReasonWapImg;

    @Schema(description = "退货物流公司 / 送货人")
    private String refundReturnDeliveryName;

    @Schema(description = "退货物流单号 / 送货人电话")
    private String refundReturnDeliveryId;

    @Schema(description = "买家填写退货物流时间")
    private LocalDateTime refundReturnTime;

    @Schema(description = "退款申请时间")
    private LocalDateTime refundReasonTime;

    @Schema(description = "不退款理由（拒绝退款时）")
    private String refundReason;

    @Schema(description = "退款金额")
    private BigDecimal refundPrice;

    @Schema(description = "发货类型：express 快递，send 送货，fictitious 虚拟")
    private String deliveryType;

    @Schema(description = "快递名称 / 送货人姓名")
    private String deliveryName;

    @Schema(description = "快递单号 / 送货人电话")
    private String deliveryId;

    @Schema(description = "快递公司编码")
    private String deliveryCode;

    @Schema(description = "买家留言")
    private String mark;

    @Schema(description = "商家备注")
    private String remark;

    @Schema(description = "用户是否删除")
    private Boolean isDel;

    @Schema(description = "后台是否删除（须用户先删）")
    private Boolean isSystemDel;

    @Schema(description = "改价前支付金额")
    private BigDecimal beforePayPrice;

    @Schema(description = "是否改价")
    private Boolean isAlterPrice;

    @Schema(description = "租户ID")
    private Long tenantId;
}