package com.bill.portal.mall.product.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 商品详情（规格带规格值，附保障服务列表）
 */
@Data
@Schema(description = "商品详情")
public class ProductInfoVo implements Serializable {

    private static final long serialVersionUID = 1L;

    @Schema(description = "商品ID")
    private Long id;

    @Schema(description = "商品图片")
    private String image;

    @Schema(description = "轮播图")
    private List<String> sliderImage;

    @Schema(description = "商品名称")
    private String storeName;

    @Schema(description = "关键字")
    private String keyword;

    @Schema(description = "分类id，逗号分隔")
    private String cateId;

    @Schema(description = "品牌ID")
    private Long brandId;

    @Schema(description = "单位名")
    private String unitName;

    @Schema(description = "排序")
    private Integer sort;

    @Schema(description = "销量")
    private Integer sales;

    @Schema(description = "库存")
    private Integer stock;

    @Schema(description = "状态：false 未上架，true 上架")
    private Boolean isShow;

    @Schema(description = "是否热卖")
    private Boolean isHot;

    @Schema(description = "是否优惠")
    private Boolean isBenefit;

    @Schema(description = "是否精品")
    private Boolean isBest;

    @Schema(description = "是否新品")
    private Boolean isNew;

    @Schema(description = "是否优品推荐")
    private Boolean isGood;

    @Schema(description = "虚拟销量")
    private Integer ficti;

    @Schema(description = "运费模板ID")
    private Long tempId;

    @Schema(description = "规格：false 单规格，true 多规格")
    private Boolean specType;

    @Schema(description = "商品规格")
    private List<ProductAttrVo> attr;

    @Schema(description = "商品 SKU")
    private List<ProductSkuVo> attrValue;

    @Schema(description = "商品描述（富文本）")
    private String content;

    @Schema(description = "保障服务ID，英文逗号拼接")
    private String guaranteeIds;

    @Schema(description = "保障服务列表")
    private List<ProductGuaranteeVo> guaranteeList;

    @Schema(description = "添加时间")
    private LocalDateTime addTime;
}
