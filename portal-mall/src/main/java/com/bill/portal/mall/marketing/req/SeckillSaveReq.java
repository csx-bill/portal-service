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
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 秒杀商品保存（新增 / 修改）
 * <p>
 * 规格与 SKU 整体提交；每条 SKU 的限量须不大于库存；price / cost / ot_price / stock / quota
 * 由所选 SKU 计算得出（最低价一行 + 限量合计），无需提交。
 */
@Data
@Schema(description = "秒杀商品保存")
public class SeckillSaveReq implements Serializable {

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

    @NotBlank(message = "请填写商品标题")
    @Schema(description = "活动标题（未删除记录中唯一）")
    private String title;

    @Schema(description = "简介")
    private String info;

    @NotBlank(message = "请填写单位名称")
    @Schema(description = "单位名称")
    private String unitName;

    @NotNull(message = "请选择运费模板")
    @Schema(description = "运费模板ID")
    private Long tempId;

    @NotNull(message = "请填写当天参与活动次数")
    @Min(value = 1, message = "当天参与活动次数必须大于0")
    @Schema(description = "每人当天参与次数")
    private Integer num;

    @NotNull(message = "请选择活动日期")
    @Schema(description = "活动开始日期")
    private LocalDateTime startTime;

    @NotNull(message = "请选择活动日期")
    @Schema(description = "活动结束日期")
    private LocalDateTime stopTime;

    @NotNull(message = "请选择活动时间")
    @Schema(description = "时段ID（mall_seckill_time.id）")
    private Long timeId;

    @NotNull(message = "请选择活动状态")
    @Min(0)
    @Max(1)
    @Schema(description = "活动状态：0 关闭，1 开启")
    private Integer status;

    @Schema(description = "排序")
    private Integer sort;

    @NotNull(message = "规格类型不能为空")
    @Schema(description = "规格类型：false 单规格，true 多规格")
    private Boolean specType;

    @NotEmpty(message = "请设置商品规格")
    @Schema(description = "规格名列表")
    private List<MarketingAttrReq> attr;

    @NotEmpty(message = "请设置商品规格值")
    @Schema(description = "SKU 列表（多规格时为勾选参与活动的规格）")
    private List<MarketingSkuReq> attrValue;

    @Schema(description = "活动详情（富文本）")
    private String content;
}
