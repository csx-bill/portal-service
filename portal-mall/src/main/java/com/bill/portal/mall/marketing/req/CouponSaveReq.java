package com.bill.portal.mall.marketing.req;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import org.hibernate.validator.constraints.Range;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 优惠券保存（新增 / 复制新增）
 * <p>
 * isForever 领取是否限时：false 不限时（领取开始时间取当前，结束时间为空即永久可领），true 需传领取时间段；
 * isFixedTime 使用有效期：false 按 day 天数，true 需传使用时间段；无门槛时 minPrice 传 0，不限量时 total 传 0。
 */
@Data
@Schema(description = "优惠券保存")
public class CouponSaveReq implements Serializable {

    private static final long serialVersionUID = 1L;

    @NotBlank(message = "请填写优惠券名称")
    @Schema(description = "优惠券名称，最长 64 字")
    private String name;

    @NotNull(message = "请填写优惠券面值")
    @DecimalMax(value = "99999.99", message = "优惠券面值不能大于99999.99")
    @Schema(description = "兑换的优惠券面值")
    private BigDecimal money;

    @NotNull(message = "请设置是否限量")
    @Schema(description = "是否限量，false 不限量（total 传 0），true 限量")
    private Boolean isLimited;

    @Schema(description = "发放总数（限量时必填且大于 0）")
    private Integer total;

    @Range(min = 1, max = 3, message = "请选择优惠券使用类型")
    @Schema(description = "使用类型：1 全场通用，2 商品券，3 品类券")
    private Integer useType;

    @Schema(description = "商品id/分类id，多个逗号分隔（商品券 / 品类券必填）")
    private String primaryKey;

    @NotNull(message = "请填写最低消费")
    @DecimalMax(value = "99999.99", message = "最低消费金额不能大于99999.99")
    @Schema(description = "最低消费，0 代表不限制")
    private BigDecimal minPrice;

    @NotNull(message = "请选择领取是否限时")
    @Schema(description = "领取是否限时：false 不限时，true 需传领取时间段")
    private Boolean isForever;

    @Schema(description = "可领取开始时间（限时领取时必填）")
    private LocalDateTime receiveStartTime;

    @Schema(description = "可领取结束时间（限时领取时必填）")
    private LocalDateTime receiveEndTime;

    @NotNull(message = "请设置是否固定使用时间")
    @Schema(description = "是否固定使用时间：false 领取后 N 天内有效，true 固定时间段")
    private Boolean isFixedTime;

    @Schema(description = "可使用时间范围 开始时间（固定时间段时必填）")
    private LocalDateTime useStartTime;

    @Schema(description = "可使用时间范围 结束时间（固定时间段时必填）")
    private LocalDateTime useEndTime;

    @Max(value = 999, message = "天数不能超过999天")
    @Schema(description = "天数（按天数有效期时必填且大于 0）")
    private Integer day;

    @NotNull(message = "请选择优惠券领取方式")
    @Range(min = 1, max = 3, message = "请选择优惠券领取方式")
    @Schema(description = "优惠券类型：1 手动领取，2 新人券，3 赠送券")
    private Integer type;

    @NotNull(message = "排序不能为空")
    @Min(value = 0, message = "排序不能小于0")
    @Schema(description = "排序")
    private Integer sort;

    @NotNull(message = "优惠券状态不能为空")
    @Schema(description = "状态：false 关闭，true 开启")
    private Boolean status;
}
