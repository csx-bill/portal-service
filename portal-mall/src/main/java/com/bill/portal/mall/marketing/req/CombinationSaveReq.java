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
 * 拼团商品保存（新增 / 修改）
 * <p>
 * 单规格时 SKU 只能一条；活动结束时间必须晚于当前时间；拼团人数 ≥ 2、单次购买数量 ≤ 购买数量限制、
 * 补齐人数 ≤ 拼团人数 - 1；price / ot_price / cost 取最低价 SKU，stock 为 SKU 库存合计、quota 为限量合计。
 */
@Data
@Schema(description = "拼团商品保存")
public class CombinationSaveReq implements Serializable {

    private static final long serialVersionUID = 1L;

    @NotNull(message = "请选择商品")
    @Schema(description = "商品ID（mall_product.id）")
    private Long productId;

    @NotBlank(message = "请上传商品主图")
    @Schema(description = "推荐图")
    private String image;

    @NotEmpty(message = "请上传商品轮播图")
    @Size(max = 10, message = "轮播图最多10张")
    @Schema(description = "轮播图列表")
    private List<String> images;

    @NotBlank(message = "请填写拼团名称")
    @Schema(description = "拼团名称")
    private String title;

    @NotNull(message = "请填写拼团人数")
    @Min(value = 2, message = "拼团人数不能小于2")
    @Schema(description = "参团人数")
    private Integer people;

    @Schema(description = "简介")
    private String info;

    @NotBlank(message = "请填写单位名称")
    @Schema(description = "单位名称")
    private String unitName;

    @NotNull(message = "请选择运费模板")
    @Schema(description = "运费模板ID")
    private Long tempId;

    @NotNull(message = "请填写购买数量限制")
    @Min(value = 1, message = "购买数量限制必须大于0")
    @Schema(description = "活动期内每人最多参与次数")
    private Integer num;

    @NotNull(message = "请填写单次购买数量限制")
    @Min(value = 1, message = "单次购买数量限制必须大于0")
    @Schema(description = "单次购买数量限制")
    private Integer onceNum;

    @NotNull(message = "请填写补齐人数")
    @Min(value = 0, message = "补齐人数不能小于0")
    @Schema(description = "虚拟成团补齐人数")
    private Integer virtualRation;

    @NotNull(message = "请填写拼团时效")
    @Min(value = 1, message = "拼团时效必须大于0")
    @Schema(description = "拼团时效（小时），超时未成团判定失败")
    private Integer effectiveTime;

    @NotNull(message = "请选择活动状态")
    @Schema(description = "商品状态：false 关闭，true 开启")
    private Boolean isShow;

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

    @NotEmpty(message = "请设置商品规格值")
    @Schema(description = "SKU 列表（多规格时为勾选参与拼团的规格）")
    private List<MarketingSkuReq> attrValue;

    @Schema(description = "活动详情（富文本）")
    private String content;
}
