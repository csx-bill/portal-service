package com.bill.portal.mall.product.req;

import com.bill.portal.mall.product.dto.ProductAttrItem;
import com.bill.portal.mall.product.dto.ProductSkuItem;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.io.Serializable;
import java.util.List;

/**
 * 商品新增/修改请求
 */
@Data
@Schema(description = "商品保存请求")
public class ProductSaveReq implements Serializable {

    private static final long serialVersionUID = 1L;

    @Schema(description = "商品id|添加时不填，修改时必填")
    private Long id;

    @NotBlank(message = "商品图片不能为空")
    @Size(max = 255, message = "商品图片名称长度不能超过255个字符")
    @Schema(description = "商品图片")
    private String image;

    @NotEmpty(message = "轮播图不能为空")
    @Schema(description = "轮播图")
    private List<String> sliderImage;

    @NotBlank(message = "商品名称不能为空")
    @Size(max = 30, message = "商品名称长度不能超过30个字")
    @Schema(description = "商品名称")
    private String storeName;

    @NotBlank(message = "关键字不能为空")
    @Size(max = 255, message = "关键字长度不能超过255个字符")
    @Schema(description = "关键字")
    private String keyword;

    @NotBlank(message = "商品分类不能为空")
    @Size(max = 512, message = "商品分类组合长度不能超过512个字符")
    @Schema(description = "分类id，逗号分隔")
    private String cateId;

    @Schema(description = "品牌ID")
    private Long brandId;

    @NotBlank(message = "单位名称不能为空")
    @Size(max = 32, message = "单位名长度不能超过32个字符")
    @Schema(description = "单位名")
    private String unitName;

    @Schema(description = "排序")
    private Integer sort;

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

    @NotNull(message = "运费模板不能为空")
    @Schema(description = "运费模板ID")
    private Long tempId;

    @NotNull(message = "商品规格类型不能为空")
    @Schema(description = "规格：false 单规格，true 多规格")
    private Boolean specType;

    @Valid
    @NotEmpty(message = "商品属性不能为空")
    @Schema(description = "商品属性")
    private List<ProductAttrItem> attr;

    @Valid
    @NotEmpty(message = "商品属性详情不能为空")
    @Schema(description = "商品属性详情（SKU）")
    private List<ProductSkuItem> attrValue;

    @Schema(description = "商品描述（富文本）")
    private String content;

    @Schema(description = "保障服务ids（英文逗号拼接）")
    private String guaranteeIds;
}
