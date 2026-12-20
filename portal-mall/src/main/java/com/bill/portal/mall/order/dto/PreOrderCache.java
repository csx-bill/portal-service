package com.bill.portal.mall.order.dto;

import lombok.Data;

import java.io.Serializable;
import java.util.List;

/**
 * 预下单缓存（Redis 60 分钟）：下单来源 + 商品行
 */
@Data
public class PreOrderCache implements Serializable {

    private static final long serialVersionUID = 1L;

    /** 下单来源：cart 购物车，buyNow 立即购买 */
    private String type;

    /** 购物车勾选行（type=cart 时用于下单后清空） */
    private List<Long> cartIds;

    private List<PreOrderLine> lines;
}
