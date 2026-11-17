package com.bill.portal.scrm.corp.service.impl;

import cn.hutool.json.JSONArray;
import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;
import com.bill.portal.common.core.tenant.TenantBroker;
import com.bill.portal.scrm.common.enums.SyncType;
import com.bill.portal.scrm.common.enums.TriggerType;
import com.bill.portal.scrm.contact.service.IWxContactSyncService;
import com.bill.portal.scrm.core.annotation.ConditionalOnSuiteMode;
import com.bill.portal.scrm.core.constant.WxConstants;
import com.bill.portal.scrm.corp.dto.SuiteAuthUrlVO;
import com.bill.portal.scrm.corp.dto.WxAppAdminVO;
import com.bill.portal.scrm.corp.dto.WxAppPermissionVO;
import com.bill.portal.scrm.corp.dto.WxCorpAuthInfoVO;
import com.bill.portal.scrm.corp.entity.WxCorpAuth;
import com.bill.portal.scrm.corp.service.IWxCorpAuthService;
import com.bill.portal.scrm.corp.service.IWxSuiteAuthService;
import com.bill.portal.scrm.corp.strategy.WxCorpApiStrategy;
import com.binarywang.spring.starter.wxjava.cp.service.WxCpTpMultiServices;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import me.chanjar.weixin.common.error.WxError;
import me.chanjar.weixin.common.error.WxErrorException;
import me.chanjar.weixin.common.enums.WxType;
import me.chanjar.weixin.cp.bean.WxCpTpAdmin;
import me.chanjar.weixin.cp.bean.WxCpTpAuthInfo;
import me.chanjar.weixin.cp.bean.WxCpTpPermanentCodeInfo;
import me.chanjar.weixin.cp.bean.WxTpCustomizedAuthUrl;
import me.chanjar.weixin.cp.tp.service.WxCpTpService;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * 服务商代开发（SUITE）授权生命周期服务实现
 * <p>
 * 前置条件：服务商后台模板回调 URL 指向 /scrm/cp/self/callback/{app}，
 * suite_ticket 由企微每 10 分钟推送一次，经 SuiteTicketHandler 保存到 Redis 配置存储后，
 * 模板凭证（suite_access_token）才能正常刷新。
 */
@Slf4j
@Service
@AllArgsConstructor
@ConditionalOnSuiteMode
public class WxSuiteAuthServiceImpl implements IWxSuiteAuthService {

    /**
     * 授权链接未携带 state 或 state 非租户ID格式时，回落使用的默认租户
     */
    private static final long DEFAULT_TENANT_ID = 1L;

    /**
     * 授权时自动拉取企业授权信息的重试间隔（毫秒）
     */
    private static final long AUTH_INFO_RETRY_MILLIS = 2000L;

    /**
     * 应用权限详情接口地址（使用代开发应用自身 access_token 调用，非 suite_access_token）
     */
    private static final String AGENT_GET_PERMISSIONS_URI = "/cgi-bin/agent/get_permissions";

    private final WxCpTpMultiServices wxCpTpMultiServices;

    private final IWxCorpAuthService wxCorpAuthService;

    private final WxCorpApiStrategy wxCorpApiStrategy;

    private final IWxContactSyncService wxContactSyncService;

    /**
     * 服务商模式下固定取第一个应用 key 对应的 TP 服务
     */
    private WxCpTpService getTpService() {
        return wxCpTpMultiServices.getWxCpTpService(WxConstants.XQT_SCRM);
    }

    @Override
    public String getProviderAccessToken() throws WxErrorException {
        // 获取服务商凭证：/cgi-bin/service/get_provider_token，凭据由 WxJava 缓存在 Redis 配置存储
        return getTpService().getWxCpProviderToken();
    }

    @Override
    public String getSuiteAccessToken() throws WxErrorException {
        // 获取代开发应用模板凭证：/cgi-bin/service/get_suite_token，依赖已保存的 suite_ticket
        return getTpService().getSuiteAccessToken();
    }

    @Override
    public void saveSuiteTicket(String app, String suiteTicket) {
        if (StringUtils.isBlank(suiteTicket)) {
            return;
        }
        WxCpTpService tpService = wxCpTpMultiServices.getWxCpTpService(app);
        // 写入 TP 配置存储（Redis 持久化），供 suite_access_token 刷新使用
        tpService.setSuiteTicket(suiteTicket);
        log.info("【服务商应用】suite_ticket 已保存: app={}, suiteId={}", app,
                tpService.getWxCpTpConfigStorage().getSuiteId());
    }

    @Override
    public SuiteAuthUrlVO buildAuthUrl(String state) throws WxErrorException {
        // state 缺省时用默认租户ID兜底，保证 create_auth 回调可完成租户绑定
        String finalState = StringUtils.isNotBlank(state) ? state.trim() : String.valueOf(DEFAULT_TENANT_ID);
        WxCpTpService tpService = getTpService();
        String suiteId = tpService.getWxCpTpConfigStorage().getSuiteId();
        // 获取带参授权链接：/cgi-bin/service/get_customized_auth_url，返回带参临时二维码
        WxTpCustomizedAuthUrl customizedUrl = tpService.getCustomizedAuthUrl(finalState, Collections.singletonList(suiteId));
        log.info("【服务商应用】生成带参授权链接: state={}, suiteId={}", finalState, suiteId);
        return new SuiteAuthUrlVO(customizedUrl.getQrCodeURL(), customizedUrl.getExpiresIn());
    }

    @Override
    public WxPermanentCodeResult exchangePermanentCode(String authCode) throws WxErrorException {
        WxCpTpService tpService = getTpService();
        WxCpTpPermanentCodeInfo info;
        try {
            // v2 接口耗时更短（/cgi-bin/service/v2/get_permanent_code）
            info = tpService.getV2PermanentCodeInfo(authCode);
        } catch (WxErrorException e) {
            log.warn("【服务商应用】v2获取永久授权码失败，降级旧接口重试: {}", e.getMessage());
            // 旧接口：/cgi-bin/service/get_permanent_code
            info = tpService.getPermanentCodeInfo(authCode);
        }
        WxCpTpPermanentCodeInfo.AuthCorpInfo corpInfo = info.getAuthCorpInfo();
        // permanent_code 即代开发应用的 secret
        return new WxPermanentCodeResult(info.getPermanentCode(),
                corpInfo == null ? null : corpInfo.getCorpId(),
                corpInfo == null ? null : corpInfo.getCorpName(),
                info.getState());
    }

    @Override
    public WxCorpAuthInfoVO getAuthInfo(String corpId) throws WxErrorException {
        WxCorpAuth auth = requireCorpAuth(corpId);
        WxCpTpAuthInfo tpAuthInfo = getTpService().getAuthInfo(corpId, auth.getPermanentCode());
        WxCorpAuthInfoVO vo = buildAuthInfoVO(corpId, tpAuthInfo);
        // 手动拉取的同时刷新本地授权记录（授权时自动拉取失败导致资料不全的补救入口）
        TenantBroker.runAs(auth.getTenantId(), ignored -> {
            WxCorpAuth db = wxCorpAuthService.getById(auth.getId());
            if (db == null) {
                return;
            }
            if (StringUtils.isNotBlank(vo.getCorpName())) {
                db.setCorpName(vo.getCorpName());
            }
            if (vo.getAgentId() != null) {
                db.setAgentId(vo.getAgentId().longValue());
            }
            if (StringUtils.isNotBlank(vo.getAgentName())) {
                db.setAgentName(vo.getAgentName());
            }
            if (StringUtils.isNotBlank(vo.getSquareLogoUrl())) {
                db.setSquareLogoUrl(vo.getSquareLogoUrl());
            }
            db.setAuthStatus(1);
            wxCorpAuthService.updateById(db);
        });
        log.info("【服务商应用】手动刷新企业授权信息完成: corpId={}", corpId);
        return vo;
    }

    @Override
    public WxAppPermissionVO getAppPermissions(String corpId) throws WxErrorException {
        requireCorpAuth(corpId);
        // 使用代开发应用自身 access_token 调用（企业级 WxCpService 的通用 post 自动追加 access_token）
        String resp = wxCorpApiStrategy.getWxCpService(corpId).post(AGENT_GET_PERMISSIONS_URI, "{}");
        WxError wxError = WxError.fromJson(resp, WxType.CP);
        if (wxError.getErrorCode() != 0) {
            throw new WxErrorException(wxError);
        }
        JSONObject json = JSONUtil.parseObj(resp);
        List<String> permissions = json.containsKey("app_permissions")
                ? json.getJSONArray("app_permissions").toList(String.class)
                : Collections.emptyList();
        List<WxAppPermissionVO.PermissionExt> extList = new ArrayList<>();
        JSONArray extArr = json.getJSONArray("app_permissions_ext");
        if (extArr != null) {
            for (Object item : extArr) {
                JSONObject ext = (JSONObject) item;
                extList.add(new WxAppPermissionVO.PermissionExt(
                        ext.getStr("permission_name"), ext.getLong("expire_time", 0L)));
            }
        }
        return new WxAppPermissionVO(permissions, extList);
    }

    @Override
    public List<WxAppAdminVO> getAdminList(String corpId) throws WxErrorException {
        WxCorpAuth auth = requireCorpAuth(corpId);
        // 获取应用管理员列表：/cgi-bin/service/get_admin_list（suite_access_token 身份）
        WxCpTpAdmin tpAdmin = getTpService().getAdminList(corpId,
                auth.getAgentId() == null ? null : auth.getAgentId().intValue());
        List<WxAppAdminVO> adminList = new ArrayList<>();
        if (tpAdmin.getAdmin() != null) {
            for (WxCpTpAdmin.Admin admin : tpAdmin.getAdmin()) {
                adminList.add(new WxAppAdminVO(admin.getUserId(), admin.getOpenUserId(), admin.getAuthType()));
            }
        }
        return adminList;
    }

    /**
     * 企业授权信息 SDK Bean 转 VO（应用资料取第一个应用）
     */
    private WxCorpAuthInfoVO buildAuthInfoVO(String corpId, WxCpTpAuthInfo tpAuthInfo) {
        WxCorpAuthInfoVO vo = new WxCorpAuthInfoVO();
        vo.setCorpId(corpId);
        if (tpAuthInfo.getAuthCorpInfo() != null) {
            vo.setCorpName(tpAuthInfo.getAuthCorpInfo().getCorpName());
        }
        WxCpTpAuthInfo.Agent agent = firstAgent(tpAuthInfo);
        if (agent != null) {
            vo.setAgentId(agent.getAgentId());
            vo.setAgentName(agent.getName());
            vo.setSquareLogoUrl(agent.getSquareLogoUrl());
            vo.setEditionName(agent.getEditionName());
            vo.setAppStatus(agent.getAppStatus());
            vo.setUserLimit(agent.getUserLimit());
            vo.setExpiredTime(agent.getExpiredTime());
            vo.setIsCustomizedApp(agent.getIsCustomizedApp());
        }
        return vo;
    }

    // ==================== 回调通知处理 ====================

    @Override
    public void handleCreateAuth(String app, String authCode, String authCorpId, String state) {
        // 1. state 为生成授权链接时携带的租户ID，缺失或非法时回落默认租户
        Long tenantId = parseTenantId(state);
        // 2. 临时授权码换取永久授权码（即代开发应用 secret）
        WxPermanentCodeResult codeResult;
        try {
            codeResult = exchangePermanentCode(authCode);
        } catch (WxErrorException e) {
            log.error("【服务商应用】授权成功通知处理失败：临时授权码换取永久授权码异常: corpId={}, {}",
                    authCorpId, e.getError().getErrorMsg());
            return;
        }
        String corpId = StringUtils.isNotBlank(codeResult.getCorpId()) ? codeResult.getCorpId() : authCorpId;
        String permanentCode = codeResult.getPermanentCode();
        log.info("【服务商应用】授权成功: corpId={}, tenantId={}", corpId, tenantId);

        // 3. 拉取企业授权信息补全应用详情（失败不阻塞授权落库，后续 change_auth 可补全）
        AuthDetail detail = fetchAuthDetail(corpId, permanentCode, codeResult.getCorpName());

        // 4. 落库：回调线程无租户上下文，必须 TenantBroker 指定租户
        TenantBroker.runAs(tenantId, ignored ->
                upsertCorpAuth(tenantId, corpId, detail.corpName(), detail.agentId(),
                        detail.agentName(), detail.squareLogoUrl(), permanentCode));

        // 5. 触发通讯录全量同步（best-effort，异常不中断）
        try {
            wxContactSyncService.executeFullSync(tenantId, corpId,
                    SyncType.CONTACT_FULL.getCode(), TriggerType.CALLBACK.getCode());
        } catch (Exception e) {
            log.error("【服务商应用】授权后触发通讯录全量同步失败: corpId={}", corpId, e);
        }
    }

    @Override
    public void handleChangeAuth(String app, String authCorpId) {
        WxCorpAuth auth = wxCorpAuthService.getCorpAuth(authCorpId);
        if (auth == null) {
            log.warn("【服务商应用】变更授权通知：企业未入库，忽略 corpId={}", authCorpId);
            return;
        }
        // 拉取最新授权信息刷新应用资料（拉取失败时保留原值，仅恢复授权状态）
        AuthDetail detail = fetchAuthDetail(authCorpId, auth.getPermanentCode(), auth.getCorpName());
        TenantBroker.runAs(auth.getTenantId(), ignored -> {
            WxCorpAuth db = wxCorpAuthService.getById(auth.getId());
            if (db == null) {
                return;
            }
            if (detail.agentId() != null) {
                db.setAgentId(detail.agentId().longValue());
            }
            if (StringUtils.isNotBlank(detail.agentName())) {
                db.setAgentName(detail.agentName());
            }
            if (StringUtils.isNotBlank(detail.squareLogoUrl())) {
                db.setSquareLogoUrl(detail.squareLogoUrl());
            }
            if (StringUtils.isNotBlank(detail.corpName())) {
                db.setCorpName(detail.corpName());
            }
            db.setAuthStatus(1);
            wxCorpAuthService.updateById(db);
        });
        log.info("【服务商应用】变更授权处理完成: corpId={}", authCorpId);
    }

    @Override
    public void handleCancelAuth(String app, String authCorpId) {
        WxCorpAuth auth = wxCorpAuthService.getCorpAuth(authCorpId);
        if (auth == null) {
            log.warn("【服务商应用】取消授权通知：企业未入库，忽略 corpId={}", authCorpId);
            return;
        }
        // 标记授权失效，保留记录（授权表含历史企业信息，不做物理删除）
        TenantBroker.runAs(auth.getTenantId(), ignored -> {
            WxCorpAuth db = wxCorpAuthService.getById(auth.getId());
            if (db == null) {
                return;
            }
            db.setAuthStatus(0);
            wxCorpAuthService.updateById(db);
        });
        log.info("【服务商应用】企业已取消授权: corpId={}", authCorpId);
    }

    @Override
    public void handleResetPermanentCode(String app, String authCorpId, String authCode) {
        // 服务商管理端「重新获取secret」触发：新临时授权码换取新 secret
        WxPermanentCodeResult codeResult;
        try {
            codeResult = exchangePermanentCode(authCode);
        } catch (WxErrorException e) {
            log.error("【服务商应用】重置永久授权码处理失败：临时授权码换取异常: corpId={}, {}",
                    authCorpId, e.getError().getErrorMsg());
            return;
        }
        String corpId = StringUtils.isNotBlank(codeResult.getCorpId()) ? codeResult.getCorpId() : authCorpId;
        WxCorpAuth auth = wxCorpAuthService.getCorpAuth(corpId);
        if (auth == null) {
            log.warn("【服务商应用】重置永久授权码通知：企业未入库，忽略 corpId={}", corpId);
            return;
        }
        TenantBroker.runAs(auth.getTenantId(), ignored -> {
            WxCorpAuth db = wxCorpAuthService.getById(auth.getId());
            if (db == null) {
                return;
            }
            db.setPermanentCode(codeResult.getPermanentCode());
            db.setAuthStatus(1);
            wxCorpAuthService.updateById(db);
        });
        // 实例缓存持有旧 secret，必须失效，否则后续 gettoken 会用已被作废的 secret
        wxCorpApiStrategy.evictWxCpService(corpId);
        log.info("【服务商应用】永久授权码（secret）已重置: corpId={}", corpId);
    }

    // ==================== 私有辅助 ====================

    /**
     * 企业授权信息明细（企业名称 + 应用资料），仅用于承载取值结果
     */
    private record AuthDetail(String corpName, Integer agentId, String agentName, String squareLogoUrl) {
    }

    /**
     * 拉取企业授权信息并抽取应用资料
     * 授权成功后必须自动拉取一次（瞬时抖动重试一次，间隔 {@link #AUTH_INFO_RETRY_MILLIS}）；
     * 仍失败时保留传入的企业名称兜底值、应用资料置空，不阻塞授权落库，
     * 事后可通过 GET /scrm/corp/suite/auth-info 手动刷新补全
     */
    private AuthDetail fetchAuthDetail(String corpId, String permanentCode, String fallbackCorpName) {
        String corpName = fallbackCorpName;
        Integer agentId = null;
        String agentName = null;
        String squareLogoUrl = null;
        for (int attempt = 1; attempt <= 2; attempt++) {
            try {
                WxCpTpAuthInfo tpAuthInfo = getTpService().getAuthInfo(corpId, permanentCode);
                if (StringUtils.isBlank(corpName) && tpAuthInfo.getAuthCorpInfo() != null) {
                    corpName = tpAuthInfo.getAuthCorpInfo().getCorpName();
                }
                WxCpTpAuthInfo.Agent agent = firstAgent(tpAuthInfo);
                if (agent != null) {
                    agentId = agent.getAgentId();
                    agentName = agent.getName();
                    squareLogoUrl = agent.getSquareLogoUrl();
                }
                return new AuthDetail(corpName, agentId, agentName, squareLogoUrl);
            } catch (WxErrorException e) {
                log.warn("【服务商应用】自动拉取企业授权信息失败(第{}次): corpId={}, {}",
                        attempt, corpId, e.getMessage());
                if (attempt < 2) {
                    try {
                        Thread.sleep(AUTH_INFO_RETRY_MILLIS);
                    } catch (InterruptedException ie) {
                        Thread.currentThread().interrupt();
                        break;
                    }
                }
            }
        }
        return new AuthDetail(corpName, agentId, agentName, squareLogoUrl);
    }

    /**
     * 查询企业授权记录，未授权入库时抛出明确异常（原实现此处会 NPE）
     */
    private WxCorpAuth requireCorpAuth(String corpId) {
        WxCorpAuth auth = wxCorpAuthService.getCorpAuth(corpId);
        if (auth == null) {
            throw new IllegalArgumentException("企业[" + corpId + "]尚未授权入库，请先完成扫码授权");
        }
        return auth;
    }

    /**
     * 解析授权信息中的应用详情（取第一个应用；代开发应用一个模板对应一个应用）
     */
    private WxCpTpAuthInfo.Agent firstAgent(WxCpTpAuthInfo tpAuthInfo) {
        WxCpTpAuthInfo.AuthInfo inner = tpAuthInfo.getAuthInfo();
        if (inner == null || inner.getAgents() == null || inner.getAgents().isEmpty()) {
            return null;
        }
        return inner.getAgents().get(0);
    }

    /**
     * 新增或更新企业授权记录（须在 TenantBroker 租户上下文中调用）
     */
    private void upsertCorpAuth(Long tenantId, String corpId, String corpName,
                                Integer agentId, String agentName, String squareLogoUrl,
                                String permanentCode) {
        WxCorpAuth exist = wxCorpAuthService.getCorpAuth(corpId);
        if (exist == null) {
            WxCorpAuth auth = new WxCorpAuth();
            auth.setCorpId(corpId);
            auth.setCorpName(corpName);
            auth.setAgentId(agentId == null ? null : agentId.longValue());
            auth.setAgentName(agentName);
            auth.setSquareLogoUrl(squareLogoUrl);
            auth.setApp(WxConstants.XQT_SCRM);
            auth.setPermanentCode(permanentCode);
            auth.setCorpType("SUITE"); // 服务商代开发
            auth.setAuthStatus(1);
            auth.setTenantId(tenantId);
            wxCorpAuthService.save(auth);
            log.info("【服务商应用】新增企业授权记录: corpId={}, tenantId={}", corpId, tenantId);
        } else {
            exist.setPermanentCode(permanentCode);
            if (StringUtils.isNotBlank(corpName)) {
                exist.setCorpName(corpName);
            }
            if (agentId != null) {
                exist.setAgentId(agentId.longValue());
            }
            if (StringUtils.isNotBlank(agentName)) {
                exist.setAgentName(agentName);
            }
            if (StringUtils.isNotBlank(squareLogoUrl)) {
                exist.setSquareLogoUrl(squareLogoUrl);
            }
            exist.setAuthStatus(1);
            wxCorpAuthService.updateById(exist);
            log.info("【服务商应用】更新企业授权记录: corpId={}", corpId);
        }
    }

    /**
     * 解析授权链接 state 参数为租户ID，非法或缺失时回落默认租户
     */
    private Long parseTenantId(String state) {
        if (StringUtils.isNotBlank(state)) {
            try {
                return Long.valueOf(state.trim());
            } catch (NumberFormatException e) {
                log.warn("【服务商应用】授权 state 非租户ID格式: {}，回落默认租户 {}", state, DEFAULT_TENANT_ID);
            }
        }
        return DEFAULT_TENANT_ID;
    }
}
