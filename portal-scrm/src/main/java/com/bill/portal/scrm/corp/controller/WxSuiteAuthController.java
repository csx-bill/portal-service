package com.bill.portal.scrm.corp.controller;

import com.bill.portal.common.core.model.R;
import com.bill.portal.scrm.core.annotation.ConditionalOnSuiteMode;
import com.bill.portal.scrm.corp.dto.SuiteAuthUrlVO;
import com.bill.portal.scrm.corp.dto.WxAppAdminVO;
import com.bill.portal.scrm.corp.dto.WxAppPermissionVO;
import com.bill.portal.scrm.corp.dto.WxCorpAuthInfoVO;
import com.bill.portal.scrm.corp.service.IWxSuiteAuthService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import me.chanjar.weixin.common.error.WxErrorException;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 服务商代开发（SUITE）授权管理接口
 * <p>
 * 说明：服务商凭证、模板凭证端点仅供联调/排查使用（验证 suite_ticket 接收与凭据刷新链路），
 * 永久授权码（secret）属高敏凭据，仅在服务层内部使用，不对外提供查询端点。
 */
@Slf4j
@RestController
@RequestMapping("/scrm/corp/suite")
@Tag(name = "服务商代开发授权管理")
@AllArgsConstructor
@Validated
@ConditionalOnSuiteMode
public class WxSuiteAuthController {

    private final IWxSuiteAuthService wxSuiteAuthService;

    @GetMapping("/provider-token")
    @Operation(summary = "获取服务商凭证", description = "provider_access_token（有效期2小时，WxJava已缓存刷新）；仅供联调排查，请勿透传给前端")
    public R<String> providerToken() {
        try {
            return R.success(wxSuiteAuthService.getProviderAccessToken());
        } catch (WxErrorException e) {
            log.error("获取服务商凭证失败", e);
            return R.fail("获取服务商凭证失败: " + e.getError().getErrorMsg());
        }
    }

    @GetMapping("/suite-token")
    @Operation(summary = "获取代开发应用模板凭证", description = "suite_access_token（有效期2小时）；依赖回调已收到 suite_ticket，未收到时返回明确错误；仅供联调排查，请勿透传给前端")
    public R<String> suiteToken() {
        try {
            return R.success(wxSuiteAuthService.getSuiteAccessToken());
        } catch (WxErrorException e) {
            log.error("获取代开发应用模板凭证失败", e);
            return R.fail("获取代开发应用模板凭证失败: " + e.getError().getErrorMsg());
        }
    }

    @PostMapping("/auth-url")
    @Operation(summary = "获取带参授权链接", description = "生成代开发模板的带参授权二维码；state 建议传租户ID，授权成功回调原样带回用于租户绑定")
    public R<SuiteAuthUrlVO> authUrl(@RequestParam("state") @NotBlank String state) {
        try {
            return R.success(wxSuiteAuthService.buildAuthUrl(state));
        } catch (WxErrorException e) {
            log.error("获取带参授权链接失败: state={}", state, e);
            return R.fail("获取带参授权链接失败: " + e.getError().getErrorMsg());
        }
    }

    @GetMapping("/auth-info")
    @Operation(summary = "获取企业授权信息", description = "拉取企业在代开发应用下的授权详情（应用名称/头像/版本/状态等），并同步刷新本地 wx_corp_auth；授权资料不全时可手动调用补全")
    public R<WxCorpAuthInfoVO> authInfo(@RequestParam("corpId") @NotBlank String corpId) {
        try {
            return R.success(wxSuiteAuthService.getAuthInfo(corpId));
        } catch (Exception e) {
            log.error("获取企业授权信息失败: corpId={}", corpId, e);
            return R.fail("获取企业授权信息失败: " + e.getMessage());
        }
    }

    @GetMapping("/permissions")
    @Operation(summary = "获取应用权限详情", description = "查询代开发应用在企业侧实际生效的权限列表")
    public R<WxAppPermissionVO> permissions(@RequestParam("corpId") @NotBlank String corpId) {
        try {
            return R.success(wxSuiteAuthService.getAppPermissions(corpId));
        } catch (Exception e) {
            log.error("获取应用权限详情失败: corpId={}", corpId, e);
            return R.fail("获取应用权限详情失败: " + e.getMessage());
        }
    }

    @GetMapping("/admin-list")
    @Operation(summary = "获取应用管理员列表", description = "查询企业内代开发应用的管理员（超级管理员/二级管理员）")
    public R<List<WxAppAdminVO>> adminList(@RequestParam("corpId") @NotBlank String corpId) {
        try {
            return R.success(wxSuiteAuthService.getAdminList(corpId));
        } catch (Exception e) {
            log.error("获取应用管理员列表失败: corpId={}", corpId, e);
            return R.fail("获取应用管理员列表失败: " + e.getMessage());
        }
    }
}
