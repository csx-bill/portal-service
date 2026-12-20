package com.bill.portal.mall.marketing.req;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 砍价商品保存（新增 / 修改）
 * <p>
 * 单规格活动：attrValue 只能有一条；须满足 起始金额 - 最低价 ≥ peopleNum × 0.01（每人至少砍 1 分）；
 * price / minPrice / cost / stock / quota 取该条 SKU。
 */
@Data
@Schema(description = "砍价商品保存")
public class BargainSaveReq implements Serializable {

    private static final long serialVersionUID = 1L;

    @NotNull(message = "请选择商品")
    @Schema(description = "商品ID（mall_product.id）")
    private Long productId;

    @NotBlank(message = "请填写砍价活动名称")
    @Schema(description = "砍价活动名称")
    private String title;

    @NotBlank(message = "请上传商品主图")
    @Schema(description = "活动图片")
    private String image;

    @NotEmpty(message = "请上传商品轮播图")
    @Size(max = 10, message = "轮播图最多10张")
    @Schema(description = "轮播图列表")
    private List<String> images;

    @Schema(description = "砍价商品名称（不传取商品名称）")
    private String storeName;

    @NotBlank(message = "请填写单位名称")
    @Schema(description = "单位名称")
    private String unitName;

    @NotNull(message = "请选择运费模板")
    @Schema(description = "运费模板ID")
    private Long tempId;

    @NotNull(message = "请填写购买数量限制")
    @Min(value = 1, message = "购买数量限制必须大于0")
    @Schema(description = "单个活动每个用户发起砍价次数限制")
    private Integer num;

    @NotNull(message = "请填写帮砍次数")
    @Min(value = 1, message = "帮砍次数必须大于0")
    @Schema(description = "帮砍次数（单个商品用户可以帮砍的次数）")
    private Integer bargainNum;

    @NotNull(message = "请填写砍价人数")
    @Min(value = 2, message = "砍价人数不能小于2")
    @Schema(description = "帮助砍价好友人数（需多少人砍价成功）")
    private Integer peopleNum;

    @NotNull(message = "请选择活动状态")
    @Schema(description = "砍价状态：false 关闭，true 开启")
    private Boolean status;

    @Schema(description = "砍价活动简介")
    private String info;

    @Schema(description = "排序")
    private Integer sort;

    @NotNull(message = "请选择活动日期")
    @Schema(description = "活动开始日期")
    private LocalDateTime startTime;

    @NotNull(message = "请选择活动日期")
    @Schema(description = "活动结束日期")
    private LocalDateTime stopTime;

    @NotNull(message = "规格类型不能为空")
    @Schema(description = "规格类型：false 单规格，true 多规格")
    private Boolean specType;

    @NotEmpty(message = "请设置商品规格")
    @Schema(description = "规格名列表")
    private List<MarketingAttrReq> attr;

    @NotEmpty(message = "请选择砍价规格")
    @Schema(description = "SKU 列表（砍价为单规格，只能一条）")
    private List<MarketingSkuReq> attrValue;

    @Schema(description = "砍价规则（富文本）")
    private String content;
}
