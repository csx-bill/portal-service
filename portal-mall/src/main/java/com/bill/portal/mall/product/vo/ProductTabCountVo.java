package com.bill.portal.mall.product.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/**
 * 商品管理 tabs 表头
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "商品管理 tabs 表头")
public class ProductTabCountVo implements Serializable {

    private static final long serialVersionUID = 1L;

    @Schema(description = "数量")
    private Integer count;

    @Schema(description = "名称")
    private String name;

    @Schema(description = "类型：1 出售中，2 仓库中，3 已售罄，4 警戒库存")
    private Integer type;
}
