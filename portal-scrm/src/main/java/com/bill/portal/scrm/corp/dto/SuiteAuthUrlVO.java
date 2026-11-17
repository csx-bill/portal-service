package com.bill.portal.scrm.corp.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 获取带参授权链接 响应VO
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "带参授权链接")
public class SuiteAuthUrlVO {

    @Schema(description = "带参授权二维码链接，企业管理员扫码后进入授权页；state 已随链接携带，授权成功回调时原样带回")
    private String authUrl;

    @Schema(description = "链接有效期（秒）")
    private Integer expiresIn;
}
