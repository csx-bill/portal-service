package com.bill.portal.mall.marketing.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.bill.portal.common.core.model.BaseEntity;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;

/**
 * 营销活动规格名（秒杀 / 砍价 / 拼团共用）
 * <p>
 * 活动商品不占用商品域的规格表：规格与 SKU 另存本表与 mall_marketing_attr_value，
 * 以 activity_type + activity_id 归属，保存时整体删旧插新。
 */
@Data
@TableName(value = "mall_marketing_attr")
@Schema(description = "营销活动规格名")
public class MallMarketingAttr extends BaseEntity implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(type = IdType.ASSIGN_ID)
    @Schema(description = "主键ID")
    private Long id;

    @Schema(description = "活动类型：1 秒杀，2 砍价，3 拼团")
    private Integer activityType;

    @Schema(description = "活动商品ID（对应活动表的 id）")
    private Long activityId;

    @Schema(description = "规格名")
    private String attrName;

    @Schema(description = "规格值，多个逗号分隔")
    private String attrValues;

    @Schema(description = "是否显示规格图")
    private Boolean isShowImage;

    @Schema(description = "租户ID")
    private Long tenantId;
}
