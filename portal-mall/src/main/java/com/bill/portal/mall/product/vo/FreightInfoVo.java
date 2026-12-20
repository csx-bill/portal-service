package com.bill.portal.mall.product.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.List;

/**
 * 运费模板详情（区域/包邮规则按 uniqid 分组）
 */
@Data
@Schema(description = "运费模板详情")
public class FreightInfoVo implements Serializable {

    private static final long serialVersionUID = 1L;

    @Schema(description = "编号")
    private Long id;

    @Schema(description = "模板名称")
    private String name;

    @Schema(description = "计费方式：1 按件数，2 按重量，3 按体积")
    private Integer type;

    @Schema(description = "包邮类型：0 全国包邮，1 部分包邮，2 不包邮")
    private Integer appoint;

    @Schema(description = "排序")
    private Integer sort;

    @Schema(description = "区域运费列表（每行 title 已加方括号）")
    private List<FreightRegionGroupVo> regionList;

    @Schema(description = "包邮规则列表（每行 title 已加方括号）")
    private List<FreightFreeGroupVo> freeList;
}
