package com.bill.portal.mall.user.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.bill.portal.common.core.model.BaseEntity;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;

/**
 * 商城用户收货地址
 * <p>
 * cityId 为区县（叶子）城市 id，与运费模板区域行的 city_id 同口径；
 * 订单只保存拼接后的地址字符串（省市区 + 详址）。
 */
@Data
@TableName(value = "mall_user_address")
@Schema(description = "收货地址")
public class MallUserAddress extends BaseEntity implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(type = IdType.ASSIGN_ID)
    @Schema(description = "地址ID")
    private Long id;

    @Schema(description = "用户ID（mall_user.id）")
    private Long userId;

    @Schema(description = "收货人姓名")
    private String realName;

    @Schema(description = "收货人电话")
    private String phone;

    @Schema(description = "收货人所在省")
    private String province;

    @Schema(description = "收货人所在市")
    private String city;

    @Schema(description = "城市id（区县叶子 id）")
    private Integer cityId;

    @Schema(description = "收货人所在区")
    private String district;

    @Schema(description = "收货人详细地址")
    private String detail;

    @Schema(description = "是否默认地址")
    private Boolean isDefault;

    @Schema(description = "租户ID")
    private Long tenantId;
}