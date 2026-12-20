package com.bill.portal.mall.product.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;

/**
 * 省市区字典（静态数据，非租户表）
 * <p>
 * cityId 为城市编码（主键，运费模板引用它），parentId 为父级的 cityId
 */
@Data
@TableName("mall_region")
@Schema(description = "省市区")
public class MallRegion implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(value = "city_id", type = IdType.INPUT)
    @Schema(description = "城市id")
    private Integer cityId;

    @Schema(description = "父级id（父级的 city_id）")
    private Integer parentId;

    @Schema(description = "名称")
    private String name;
}
