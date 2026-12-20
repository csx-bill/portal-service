package com.bill.portal.mall.points.req;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.io.Serializable;

/**
 * 积分兑换商品追加库存
 */
@Data
public class PointsStockReq implements Serializable {

    private static final long serialVersionUID = 1L;

    @NotNull(message = "请填写追加库存")
    @Min(value = 1, message = "追加库存必须大于0")
    private Integer num;
}