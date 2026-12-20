package com.bill.portal.mall.product.vo;

import com.bill.portal.mall.product.entity.MallCategory;
import com.fasterxml.jackson.annotation.JsonInclude;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.ArrayList;
import java.util.List;

/**
 * 分类树节点（子节点字段为 child，为空时不序列化）
 */
@Data
@EqualsAndHashCode(callSuper = true)
@Schema(description = "分类树节点")
public class CategoryTreeVo extends MallCategory {

    private static final long serialVersionUID = 1L;

    @JsonInclude(JsonInclude.Include.NON_EMPTY)
    @Schema(description = "子分类")
    private List<CategoryTreeVo> child = new ArrayList<>();
}
