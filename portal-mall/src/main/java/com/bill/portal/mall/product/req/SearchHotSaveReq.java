package com.bill.portal.mall.product.req;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.io.Serializable;

/**
 * 搜索热词保存
 */
@Data
@Schema(description = "搜索热词保存")
public class SearchHotSaveReq implements Serializable {

    private static final long serialVersionUID = 1L;

    @NotBlank(message = "请输入搜索词")
    @Size(max = 64, message = "搜索词最长 64 字")
    private String keyword;

    private Integer sort;

    private Boolean status;
}
