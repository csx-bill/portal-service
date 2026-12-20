package com.bill.portal.mall.marketing.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 优惠券详情（复制 / 回填用）
 * <p>
 * isForever 由 receiveEndTime 推导：非空 = 限时领取；商品券时返回 productList。
 */
@Data
@Schema(description = "优惠券详情")
public class CouponInfoVo implements Serializable {

    private static final long serialVersionUID = 1L;

    @Schema(description = "优惠券ID")
    private Long id;

    @Schema(description = "优惠券名称")
    private String name;

    @Schema(description = "兑换的优惠券面值")
    private BigDecimal money;

    @Schema(description = "是否限量")
    private Boolean isLimited;

    @Schema(description = "发放总数")
    private Integer total;

    @Schema(description = "剩余数量")
    private Integer lastTotal;

    @Schema(description = "使用类型：1 全场通用，2 商品券，3 品类券")
    private Integer useType;

    @Schema(description = "商品id/分类id，多个逗号分隔")
    private String primaryKey;

    @Schema(description = "最低消费，0 代表不限制")
    private BigDecimal minPrice;

    @Schema(description = "可领取开始时间")
    private LocalDateTime receiveStartTime;

    @Schema(description = "可领取结束时间，为空表示永久可领")
    private LocalDateTime receiveEndTime;

    @Schema(description = "领取是否限时（由领取结束时间推导）")
    private Boolean isForever;

    @Schema(description = "是否固定使用时间")
    private Boolean isFixedTime;

    @Schema(description = "可使用时间范围 开始时间")
    private LocalDateTime useStartTime;

    @Schema(description = "可使用时间范围 结束时间")
    private LocalDateTime useEndTime;

    @Schema(description = "天数（非固定使用时间时：领取后 N 天内有效）")
    private Integer day;

    @Schema(description = "优惠券类型：1 手动领取，2 新人券，3 赠送券")
    private Integer type;

    @Schema(description = "排序")
    private Integer sort;

    @Schema(description = "状态：false 关闭，true 开启")
    private Boolean status;

    @Schema(description = "商品券关联的商品卡片（useType=2 时返回）")
    private List<CouponProductVo> productList;
}
