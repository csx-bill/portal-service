package com.bill.portal.mall.product.vo;

import com.fasterxml.jackson.annotation.JsonInclude;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

/**
 * 省市区树节点（子节点字段为 child，为空时不序列化）
 */
@Data
@Schema(description = "省市区树节点")
public class RegionTreeVo implements Serializable {

    private static final long serialVersionUID = 1L;

    @Schema(description = "城市id")
    private Integer cityId;

    @Schema(description = "名称")
    private String name;

    @JsonInclude(JsonInclude.Include.NON_EMPTY)
    @Schema(description = "子节点")
    private List<RegionTreeVo> child = new ArrayList<>();
}
