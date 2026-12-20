package com.bill.portal.mall.product.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.handlers.Jackson3TypeHandler;
import com.bill.portal.common.core.model.BaseEntity;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.List;

/**
 * 商品
 * <p>
 * price / otPrice / cost 取售价最低的 SKU 一行，stock 为全部 SKU 库存合计，保存时由后端计算
 */
@Data
@TableName(value = "mall_product", autoResultMap = true)
@Schema(description = "商品")
public class MallProduct extends BaseEntity implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(type = IdType.ASSIGN_ID)
    @Schema(description = "商品ID")
    private Long id;

    @Schema(description = "商品图片")
    private String image;

    @Schema(description = "轮播图")
    @TableField(typeHandler = Jackson3TypeHandler.class)
    private List<String> sliderImage;

    @Schema(description = "商品名称")
    private String storeName;

    @Schema(description = "关键字")
    private String keyword;

    @Schema(description = "分类ID，多个英文逗号分隔")
    private String cateId;

    @Schema(description = "品牌ID")
    private Long brandId;

    @Schema(description = "商品价格")
    private BigDecimal price;

    @Schema(description = "市场价")
    private BigDecimal otPrice;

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

    @Schema(description = "成本价")
    private BigDecimal cost;

    @Schema(description = "虚拟销量")
    private Integer ficti;

    @Schema(description = "运费模板ID")
    private Long tempId;

    @Schema(description = "规格：false 单规格，true 多规格")
    private Boolean specType;

    @Schema(description = "并发版本控制")
    private Integer version;

    @Schema(description = "保障服务ID，英文逗号拼接")
    private String guaranteeIds;

    @Schema(description = "租户ID")
    private Long tenantId;
}
