package com.bill.portal.mall.product.req;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;

/**
 * 关键字查询（规格模板 / 运费模板列表共用）
 */
@Data
@Schema(description = "关键字查询")
public class KeywordsQuery implements Serializable {

    private static final long serialVersionUID = 1L;

    @Schema(description = "搜索关键字")
    private String keywords;
}
