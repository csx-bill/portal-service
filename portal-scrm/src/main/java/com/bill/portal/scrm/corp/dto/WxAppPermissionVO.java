package com.bill.portal.scrm.corp.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * 获取应用权限详情 响应VO
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "应用权限详情")
public class WxAppPermissionVO {

    @Schema(description = "应用拥有的权限列表（权限名如 externalcontact:base:base）")
    private List<String> appPermissions;

    @Schema(description = "带时效的扩展权限列表（二次授权权限，如获客助手数据权限）")
    private List<PermissionExt> appPermissionsExt;

    /**
     * 扩展权限项
     */
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Schema(description = "带时效的扩展权限项")
    public static class PermissionExt {

        @Schema(description = "权限名")
        private String permissionName;

        @Schema(description = "权限过期时间（秒级时间戳），0表示不过期")
        private Long expireTime;
    }
}
