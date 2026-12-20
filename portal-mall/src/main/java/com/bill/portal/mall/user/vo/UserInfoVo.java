package com.bill.portal.mall.user.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * 商城用户本人资料（GET /mall/user/info，商城客户端令牌）
 * <p>
 * 不含密码、账号等敏感字段；供小程序/H5 个人中心使用。
 */
@Data
@Schema(description = "商城用户本人资料")
public class UserInfoVo implements Serializable {

    private static final long serialVersionUID = 1L;

    @Schema(description = "用户ID")
    private Long id;

    @Schema(description = "用户昵称")
    private String nickname;

    @Schema(description = "用户头像")
    private String avatar;

    @Schema(description = "手机号")
    private String phone;

    @Schema(description = "真实姓名")
    private String realName;

    @Schema(description = "性别：0 未知，1 男，2 女，3 保密")
    private Integer sex;

    @Schema(description = "生日")
    private String birthday;

    @Schema(description = "用户余额")
    private BigDecimal nowMoney;

    @Schema(description = "用户剩余积分")
    private Integer integral;

    @Schema(description = "佣金金额")
    private BigDecimal brokeragePrice;

    @Schema(description = "是否为推广员")
    private Boolean isPromoter;

    @Schema(description = "下级人数")
    private Integer spreadCount;

    @Schema(description = "用户购买次数")
    private Integer payCount;

    @Schema(description = "收藏商品数量")
    private Long collectCount;

    @Schema(description = "浏览记录数量")
    private Long visitCount;

    @Schema(description = "成长值")
    private Integer growth;

    @Schema(description = "当前会员等级名称")
    private String levelName;

    @Schema(description = "当前会员折扣（100 为无折扣）")
    private Integer levelDiscount;

    @Schema(description = "当前等级权益说明")
    private String levelBenefits;
}
