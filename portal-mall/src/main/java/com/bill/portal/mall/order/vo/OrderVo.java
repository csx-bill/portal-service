package com.bill.portal.mall.order.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 订单（管理端列表 / 详情、用户端列表 / 详情共用；详情多返回用户昵称与账号手机号）
 */
@Data
@Schema(description = "订单")
public class OrderVo implements Serializable {

    private static final long serialVersionUID = 1L;

    @Schema(description = "订单ID")
    private Long id;

    @Schema(description = "订单号")
    private String orderNo;

    @Schema(description = "用户ID")
    private Long userId;

    @Schema(description = "用户昵称")
    private String nickname;

    @Schema(description = "用户账号手机号")
    private String phone;

    @Schema(description = "收货人姓名")
    private String realName;

    @Schema(description = "收货人电话")
    private String userPhone;

    @Schema(description = "收货地址")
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

    @Schema(description = "用户优惠券ID")
    private Long couponId;

    @Schema(description = "优惠券抵扣金额")
    private BigDecimal couponPrice;

    @Schema(description = "满减活动ID")
    private Long fullReductionId;

    @Schema(description = "满减活动名称")
    private String fullReductionName;

    @Schema(description = "满减优惠金额")
    private BigDecimal fullReductionPrice;

    @Schema(description = "秒杀活动ID")
    private Long seckillId;

    @Schema(description = "秒杀活动SKU ID")
    private Long seckillSkuId;

    @Schema(description = "砍价活动ID")
    private Long bargainId;

    @Schema(description = "砍价发起记录ID")
    private Long bargainUserId;

    @Schema(description = "砍价活动SKU ID")
    private Long bargainSkuId;

    @Schema(description = "拼团活动ID")
    private Long combinationId;

    @Schema(description = "拼团活动SKU ID")
    private Long combinationSkuId;

    @Schema(description = "拼团团ID")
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

    @Schema(description = "支付方式：yue / weixin")
    private String payType;

    @Schema(description = "支付方式文字")
    private String payTypeStr;

    @Schema(description = "订单状态：0 待发货，1 待收货，2 已收货待评价，3 已完成")
    private Integer status;

    @Schema(description = "退款状态：0 未退款，1 申请中，2 已退款，3 退款中，4 待退货，5 待收货")
    private Integer refundStatus;

    @Schema(description = "退款类型：1 仅退款，2 退货退款")
    private Integer refundType;

    @Schema(description = "申请退款金额")
    private BigDecimal refundApplyAmount;

    @Schema(description = "申请退款商品明细")
    private List<com.bill.portal.mall.order.dto.OrderRefundItem> refundItems;

    @Schema(description = "退款原因")
    private String refundReasonWap;

    @Schema(description = "退款说明")
    private String refundReasonWapExplain;

    @Schema(description = "退款凭证图片，多个逗号分隔")
    private String refundReasonWapImg;

    @Schema(description = "退货物流公司")
    private String refundReturnDeliveryName;

    @Schema(description = "退货物流单号")
    private String refundReturnDeliveryId;

    @Schema(description = "买家填写退货物流时间")
    private LocalDateTime refundReturnTime;

    @Schema(description = "退款申请时间")
    private LocalDateTime refundReasonTime;

    @Schema(description = "拒绝退款原因")
    private String refundReason;

    @Schema(description = "退款金额")
    private BigDecimal refundPrice;

    @Schema(description = "发货类型：express / send / fictitious")
    private String deliveryType;

    @Schema(description = "快递公司 / 送货人姓名")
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

    @Schema(description = "后台是否删除")
    private Boolean isSystemDel;

    @Schema(description = "改价前支付金额")
    private BigDecimal beforePayPrice;

    @Schema(description = "是否已改价")
    private Boolean isAlterPrice;

    @Schema(description = "创建时间")
    private LocalDateTime createTime;

    @Schema(description = "订单状态文案")
    private OrderStatusVo statusStr;

    @Schema(description = "订单商品明细")
    private List<OrderItemVo> items;

    @Schema(description = "订单商品评价（管理端详情）")
    private List<com.bill.portal.mall.product.entity.MallProductReply> replies;
}