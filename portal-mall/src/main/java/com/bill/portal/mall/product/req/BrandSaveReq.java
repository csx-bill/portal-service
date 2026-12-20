package com.bill.portal.mall.product.req;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.io.Serializable;

/**
 * 品牌保存
 */
@Data
@Schema(description = "品牌保存")
public class BrandSaveReq implements Serializable {

    private static final long serialVersionUID = 1L;

    @NotBlank(message = "品牌名称不能为空")
    @Size(max = 100, message = "品牌名称最长100字")
    private String name;

    @Size(max = 500, message = "LOGO地址过长")
    private String logo;

    private Integer sort;

    private Boolean status;
}
