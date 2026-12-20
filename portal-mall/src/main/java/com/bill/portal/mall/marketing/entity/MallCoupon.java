package com.bill.portal.mall.marketing.entity;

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
 * 优惠券（一张记录 = 一个券批次）
 * <p>
 * useType 使用类型：1 全场通用，2 商品券，3 品类券；type 领取方式：1 手动领取，2 新人券，3 赠送券；
 * receiveEndTime 为空表示永久可领；isFixedTime 为否时领取后 day 天内有效。
 */
@Data
@TableName(value = "mall_coupon", autoResultMap = true)
@Schema(description = "优惠券")
public class MallCoupon extends BaseEntity implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(type = IdType.ASSIGN_ID)
    @Schema(description = "优惠券ID")
    private Long id;

    @Schema(description = "优惠券名称")
    private String name;

    @Schema(description = "兑换的优惠券面值")
    private BigDecimal money;

    @Schema(description = "是否限量，false 不限量，true 限量")
    private Boolean isLimited;

    @Schema(description = "发放总数")
    private Integer total;

    @Schema(description = "剩余数量")
    private Integer lastTotal;

    @Schema(description = "使用类型：1 全场通用，2 商品券，3 品类券")
    private Integer useType;

    @Schema(description = "商品id/分类id，多个逗号分隔（useType 大于 1 时有效）")
    private String primaryKey;

    @Schema(description = "最低消费，0 代表不限制")
    private BigDecimal minPrice;

    @Schema(description = "可领取开始时间")
    private LocalDateTime receiveStartTime;

    @Schema(description = "可领取结束时间，为空表示永久可领")
    private LocalDateTime receiveEndTime;

    @Schema(description = "是否固定使用时间，false 领取后 N 天内有效，true 固定时间段")
    private Boolean isFixedTime;

    @Schema(description = "可使用时间范围 开始时间（固定时间段时有效）")
    private LocalDateTime useStartTime;

    @Schema(description = "可使用时间范围 结束时间（固定时间段时有效）")
    private LocalDateTime useEndTime;

    @Schema(description = "天数（非固定使用时间时：领取后 N 天内有效）")
    private Integer day;

    @Schema(description = "优惠券类型：1 手动领取，2 新人券，3 赠送券")
    private Integer type;

    @Schema(description = "排序")
    private Integer sort;

    @Schema(description = "状态：false 关闭，true 开启")
    private Boolean status;

    @Schema(description = "租户ID")
    private Long tenantId;
}
