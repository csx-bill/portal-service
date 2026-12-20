package com.bill.portal.mall.user.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.bill.portal.common.core.model.BaseEntity;
import com.fasterxml.jackson.annotation.JsonIgnore;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 商城用户（买家，独立于平台 sys_user）
 * <p>
 * account 与 phone 同步；password 为 BCrypt 散列（管理端与登录共用）；
 * group_id / tag_id 为逗号分隔的分组 / 标签 id；
 * now_money 余额、brokerage_price 佣金、integral 积分为资金账户；
 * spread_* / is_promoter 为分销关系（由分销域逻辑与用户管理维护）；
 * user_type / login_type 记录注册与登录来源（如 mall-mini）。
 */
@Data
@TableName(value = "mall_user")
@Schema(description = "商城用户")
public class MallUser extends BaseEntity implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(type = IdType.ASSIGN_ID)
    @Schema(description = "用户ID")
    private Long id;

    @JsonIgnore
    @Schema(description = "用户账号（与手机号一致）")
    private String account;

    @JsonIgnore
    @Schema(description = "密码（BCrypt 散列）")
    private String password;

    @JsonIgnore
    @Schema(description = "微信小程序 openid")
    private String openid;

    @JsonIgnore
    @Schema(description = "微信开放平台 unionid")
    private String unionid;

    @Schema(description = "手机号码")
    private String phone;

    @Schema(description = "用户昵称")
    private String nickname;

    @Schema(description = "用户头像")
    private String avatar;

    @Schema(description = "真实姓名")
    private String realName;

    @Schema(description = "生日")
    private String birthday;

    @Schema(description = "用户备注")
    private String mark;

    @Schema(description = "用户分组 id，多个逗号分隔")
    private String groupId;

    @Schema(description = "标签 id，多个逗号分隔")
    private String tagId;

    @Schema(description = "用户余额")
    private BigDecimal nowMoney;

    @Schema(description = "佣金金额")
    private BigDecimal brokeragePrice;

    @Schema(description = "用户剩余积分")
    private Integer integral;

    @Schema(description = "成长值")
    private Integer growth;

    @Schema(description = "状态：true 正常，false 禁止")
    private Boolean status;

    @Schema(description = "性别：0 未知，1 男，2 女，3 保密")
    private Integer sex;

    @Schema(description = "国家：中国 CN，其他 OTHER")
    private String country;

    @Schema(description = "详细地址")
    private String addres;

    @Schema(description = "推广员id（上级用户）")
    private Long spreadUid;

    @Schema(description = "推广员关联时间")
    private LocalDateTime spreadTime;

    @Schema(description = "下级人数")
    private Integer spreadCount;

    @Schema(description = "是否为推广员")
    private Boolean isPromoter;

    @Schema(description = "成为分销员时间")
    private LocalDateTime promoterTime;

    @Schema(description = "用户购买次数")
    private Integer payCount;

    @Schema(description = "用户类型（注册来源，如 mall-mini）")
    private String userType;

    @Schema(description = "登录类型（如 mall-mini）")
    private String loginType;

    @Schema(description = "添加 ip")
    private String addIp;

    @Schema(description = "最后一次登录 ip")
    private String lastIp;

    @Schema(description = "最后一次登录时间")
    private LocalDateTime lastLoginTime;

    @Schema(description = "是否注销")
    private Boolean isLogoff;

    @Schema(description = "注销时间")
    private LocalDateTime logoffTime;

    @Schema(description = "租户ID")
    private Long tenantId;
}
