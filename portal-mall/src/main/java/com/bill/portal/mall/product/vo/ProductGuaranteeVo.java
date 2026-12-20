package com.bill.portal.mall.product.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 商品保障服务
 */
@Data
@Schema(description = "商品保障服务")
public class ProductGuaranteeVo implements Serializable {

    private static final long serialVersionUID = 1L;

    @Schema(description = "保障条款ID")
    private Long id;

    @Schema(description = "保障条款名称")
    private String name;

    @Schema(description = "图标")
    private String icon;

    @Schema(description = "条款内容")
    private String content;

    @Schema(description = "排序")
    private Integer sort;

    @Schema(description = "显示状态")
    private Boolean isShow;

    @Schema(description = "创建时间")
    private LocalDateTime createTime;
}
