package com.bill.portal.scrm.corp.service;

import com.bill.portal.scrm.corp.dto.SuiteAuthUrlVO;
import com.bill.portal.scrm.corp.dto.WxAppAdminVO;
import com.bill.portal.scrm.corp.dto.WxAppPermissionVO;
import com.bill.portal.scrm.corp.dto.WxCorpAuthInfoVO;
import me.chanjar.weixin.common.error.WxErrorException;

import java.util.List;

/**
 * 服务商代开发（SUITE）授权生命周期服务
 * <p>
 * 对接企业微信服务商代开发「接口调用」与「回调通知」两类能力：
 * <ul>
 * <li>接口调用：获取服务商凭证、代开发应用模板凭证、代开发授权应用secret、
 * 带参授权链接、企业授权信息、应用权限详情、应用管理员列表</li>
 * <li>回调通知：推送suite_ticket、授权通知事件（create_auth/change_auth/cancel_auth）、
 * 重置永久授权码通知（reset_permanent_code）的落库处理</li>
 * </ul>
 * 仅在 xqt.wx.mode=SUITE 时装配。
 */
public interface IWxSuiteAuthService {

    /**
     * 获取服务商凭证（provider_access_token）
     * 服务商级 token，用于代开发应用 secret 重置等服务商身份接口
     */
    String getProviderAccessToken() throws WxErrorException;

    /**
     * 获取代开发应用模板凭证（suite_access_token）
     * 依赖已收到并保存的 suite_ticket
     */
    String getSuiteAccessToken() throws WxErrorException;

    /**
     * 保存企微推送的 suite_ticket 到 TP 配置存储（Redis 持久化）
     *
     * @param app         应用标识（回调路径中的应用 key）
     * @param suiteTicket 推送的 suite_ticket
     */
    void saveSuiteTicket(String app, String suiteTicket);

    /**
     * 获取带参授权链接（带参临时二维码）
     * state 建议传租户ID，授权成功后回调原样带回，用于绑定 wx_corp_auth.tenant_id
     *
     * @param state 授权携带的自定义参数
     */
    SuiteAuthUrlVO buildAuthUrl(String state) throws WxErrorException;

    /**
     * 代开发授权应用secret的获取
     * 用授权成功通知（或重置永久授权码通知）携带的临时授权码换取永久授权码（即应用 secret）
     * 优先走 v2 接口（耗时更短）
     */
    WxPermanentCodeResult exchangePermanentCode(String authCode) throws WxErrorException;

    /**
     * 获取企业授权信息（含代开发应用详情）
     * 同时刷新本地 wx_corp_auth 的企业名称/应用资料，授权资料不全时可手动调用补全
     */
    WxCorpAuthInfoVO getAuthInfo(String corpId) throws WxErrorException;

    /**
     * 获取应用权限详情
     * 使用代开发应用自身 access_token 调用 agent/get_permissions
     */
    WxAppPermissionVO getAppPermissions(String corpId) throws WxErrorException;

    /**
     * 获取应用管理员列表
     */
    List<WxAppAdminVO> getAdminList(String corpId) throws WxErrorException;

    // ==================== 回调通知处理（授权生命周期落库） ====================

    /**
     * 授权成功通知（create_auth）
     * 换取永久授权码 → 拉取企业授权信息 → upsert wx_corp_auth → 触发通讯录全量同步
     *
     * @param state      授权链接携带的自定义参数（租户ID），可能为空
     */
    void handleCreateAuth(String app, String authCode, String authCorpId, String state);

    /**
     * 变更授权通知（change_auth）：刷新企业授权信息（应用名称/头像/状态等）
     */
    void handleChangeAuth(String app, String authCorpId);

    /**
     * 取消授权通知（cancel_auth）：标记 wx_corp_auth.auth_status=0，保留记录
     */
    void handleCancelAuth(String app, String authCorpId);

    /**
     * 重置永久授权码通知（reset_permanent_code）
     * 服务商管理端「重新获取secret」触发：用新临时授权码换取新 secret 并更新
     */
    void handleResetPermanentCode(String app, String authCorpId, String authCode);

    /**
     * 永久授权码换取结果
     * permanent_code 即代开发应用的 secret
     */
    class WxPermanentCodeResult {

        /** 永久授权码（= 代开发应用 secret） */
        private String permanentCode;

        /** 授权企业ID */
        private String corpId;

        /** 授权企业名称 */
        private String corpName;

        /** 授权链接携带的自定义参数 */
        private String state;

        public WxPermanentCodeResult(String permanentCode, String corpId, String corpName, String state) {
            this.permanentCode = permanentCode;
            this.corpId = corpId;
            this.corpName = corpName;
            this.state = state;
        }

        public String getPermanentCode() {
            return permanentCode;
        }

        public String getCorpId() {
            return corpId;
        }

        public String getCorpName() {
            return corpName;
        }

        public String getState() {
            return state;
        }
    }
}
