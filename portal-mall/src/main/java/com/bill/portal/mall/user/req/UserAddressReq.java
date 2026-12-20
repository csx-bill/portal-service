package com.bill.portal.mall.user.req;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.io.Serializable;

/**
 * 收货地址保存（新增 / 修改）
 */
@Data
@Schema(description = "收货地址保存")
public class UserAddressReq implements Serializable {

    private static final long serialVersionUID = 1L;

    @Schema(description = "地址ID（修改时传）")
    private Long id;

    @NotBlank(message = "请填写收货人姓名")
    @Size(max = 32, message = "收货人姓名最长 32 字")
    @Schema(description = "收货人姓名")
    private String realName;

    @NotBlank(message = "请填写收货人电话")
    @Pattern(regexp = "^1\\d{10}$", message = "收货人电话格式不正确")
    @Schema(description = "收货人电话")
    private String phone;

    @NotBlank(message = "请选择所在省份")
    @Schema(description = "收货人所在省")
    private String province;

    @NotBlank(message = "请选择所在城市")
    @Schema(description = "收货人所在市")
    private String city;

    @Schema(description = "城市id（区县叶子 id，运费模板按它匹配）")
    private Integer cityId;

    @NotBlank(message = "请选择所在区县")
    @Schema(description = "收货人所在区")
    private String district;

    @NotBlank(message = "请填写详细地址")
    @Size(max = 256, message = "详细地址最长 256 字")
    @Schema(description = "收货人详细地址")
    private String detail;

    @Schema(description = "是否默认地址")
    private Boolean isDefault;
}
