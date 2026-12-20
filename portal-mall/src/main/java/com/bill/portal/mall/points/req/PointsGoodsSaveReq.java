package com.bill.portal.mall.points.req;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 积分兑换商品保存
 */
@Data
public class PointsGoodsSaveReq implements Serializable {

    private static final long serialVersionUID = 1L;

    private Long id;

    @NotNull(message = "请选择商品")
    private Long productId;

    @NotNull(message = "请选择商品规格")
    private Long skuId;

    @Min(value = 1, message = "兑换积分必须大于0")
    private Integer points;

    @DecimalMin(value = "0", message = "补付现金不能小于0")
    private BigDecimal cashPrice;

    @Min(value = 1, message = "兑换库存必须大于0")
    private Integer stock;

    private LocalDateTime startTime;

    private LocalDateTime endTime;

    @Min(value = 0, message = "每人限兑不能小于0")
    private Integer limitPerUser;

    private Integer sort;

    @NotNull(message = "请选择上架状态")
    private Boolean status;
}