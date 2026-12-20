package com.bill.portal.mall.user.auth;

import cn.dev33.satoken.context.model.SaRequest;
import cn.dev33.satoken.oauth2.SaOAuth2Manager;
import cn.dev33.satoken.oauth2.data.model.AccessTokenModel;
import cn.dev33.satoken.oauth2.data.model.request.RequestAuthModel;
import cn.dev33.satoken.oauth2.exception.SaOAuth2Exception;
import cn.dev33.satoken.oauth2.granttype.handler.SaOAuth2GrantTypeHandlerInterface;
import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.bill.portal.common.core.tenant.TenantBroker;
import com.bill.portal.mall.marketing.service.IMallCouponUserService;
import com.bill.portal.mall.pay.service.IMallWechatConfigService;
import com.bill.portal.mall.pay.vo.MiniAppConfigVo;
import com.bill.portal.mall.user.entity.MallUser;
import com.bill.portal.mall.user.mapper.MallUserMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 微信小程序登录 grant（grant_type = mall_wechat）。
 * <p>
 * 前端 uni.login 拿到 code 后调用 /oauth2/token；这里用 code 调微信
 * jscode2session 换取 openid，首次登录自动创建商城用户，已存在则复用。
 * 本地联调可开启 mall.wechat.mock-enabled，直接用 code 生成 openid，不走微信接口。
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class MallWechatGrantTypeHandler implements SaOAuth2GrantTypeHandlerInterface {

    public static final String GRANT_TYPE = "mall_wechat";

    private static final String JSCODE2SESSION_URL =
            "https://api.weixin.qq.com/sns/jscode2session";
    private static final HttpClient HTTP_CLIENT = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(5))
            .build();

    private final MallUserMapper mallUserMapper;
    private final IMallCouponUserService couponUserService;
    private final IMallWechatConfigService wechatConfigService;

    @Override
    public String getHandlerGrantType() {
        return GRANT_TYPE;
    }

    @Override
    public AccessTokenModel getAccessToken(SaRequest req, String clientId, List<String> scopes) {
        String code = req.getParamNotNull("code");
        Long tenantId = parseTenantId(req.getHeader("X-Tenant-Id"));

        WechatSession session = resolveSession(code);
        final String openid = session.openid;
        final String unionid = session.unionid;

        MallUser user = tenantId == null
                ? findByOpenid(openid)
                : TenantBroker.applyAs(tenantId, id -> findByOpenid(openid));
        if (user == null) {
            MallUser created = buildWechatUser(openid, unionid, tenantId);
            if (tenantId == null) {
                mallUserMapper.insert(created);
            } else {
                TenantBroker.runAs(tenantId, id -> mallUserMapper.insert(created));
            }
            try {
                if (tenantId == null) {
                    couponUserService.grantNewUserCoupons(created.getId());
                } else {
                    TenantBroker.runAs(tenantId,
                            id -> couponUserService.grantNewUserCoupons(created.getId()));
                }
            } catch (Exception e) {
                log.warn("新用户发放新人券失败，userId={}：{}", created.getId(), e.getMessage());
            }
            user = created;
        }
        if (!Boolean.TRUE.equals(user.getStatus())) {
            throw (new SaOAuth2Exception("此账号被禁用")).setCode(30161);
        }
        if (Boolean.TRUE.equals(user.getIsLogoff())) {
            throw (new SaOAuth2Exception("此账号已注销")).setCode(30161);
        }

        final MallUser loginUser = user;
        String ip = req.getHeader("X-Forwarded-For") != null
                ? req.getHeader("X-Forwarded-For").split(",")[0].trim()
                : "";
        Runnable touch = () -> {
            MallUser update = new MallUser();
            update.setId(loginUser.getId());
            update.setLastLoginTime(LocalDateTime.now());
            update.setLastIp(ip);
            mallUserMapper.update(update,
                    Wrappers.<MallUser>lambdaUpdate().eq(MallUser::getId, loginUser.getId()));
        };
        if (tenantId == null) {
            touch.run();
        } else {
            TenantBroker.runAs(tenantId, id -> touch.run());
        }

        RequestAuthModel ra = new RequestAuthModel();
        ra.clientId = clientId;
        ra.loginId = user.getId();
        ra.scopes = scopes;
        return SaOAuth2Manager.getDataGenerate().generateAccessToken(ra, true, (atm) -> {
            atm.grantType = GRANT_TYPE;
            Map<String, Object> extraData = new LinkedHashMap<>();
            extraData.put("username", loginUser.getPhone() == null ? "" : loginUser.getPhone());
            extraData.put("nickname", loginUser.getNickname());
            atm.extraData = extraData;
        });
    }

    private WechatSession resolveSession(String code) {
        MiniAppConfigVo config = wechatConfigService.getMiniAppConfig();
        String appId = config.getMiniAppId();
        String appSecret = config.getMiniAppSecret();
        if (StrUtil.isBlank(appId) || StrUtil.isBlank(appSecret)) {
            throw (new SaOAuth2Exception("微信登录未配置"))
                    .setCode(30161);
        }
        try {
            String url = JSCODE2SESSION_URL
                    + "?appid=" + encode(appId)
                    + "&secret=" + encode(appSecret)
                    + "&js_code=" + encode(code)
                    + "&grant_type=authorization_code";
            HttpRequest request = HttpRequest.newBuilder(URI.create(url))
                    .timeout(Duration.ofSeconds(10))
                    .GET()
                    .build();
            HttpResponse<String> response = HTTP_CLIENT.send(request,
                    HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
            JSONObject body = JSONUtil.parseObj(response.body());
            int errcode = body.getInt("errcode", 0);
            if (errcode != 0) {
                log.warn("微信 code2session 失败：errcode={}, errmsg={}",
                        errcode, body.getStr("errmsg"));
                throw (new SaOAuth2Exception("微信登录失败：" + body.getStr("errmsg", "请重试")))
                        .setCode(30161);
            }
            String openid = body.getStr("openid");
            if (StrUtil.isBlank(openid)) {
                throw (new SaOAuth2Exception("微信登录失败：未获取到 openid"))
                        .setCode(30161);
            }
            return new WechatSession(openid, body.getStr("unionid", ""));
        } catch (SaOAuth2Exception e) {
            throw e;
        } catch (Exception e) {
            log.error("调用微信 code2session 异常", e);
            throw (new SaOAuth2Exception("微信登录失败，请稍后重试")).setCode(30161);
        }
    }

    private String encode(String value) {
        return URLEncoder.encode(value, StandardCharsets.UTF_8);
    }

    private MallUser findByOpenid(String openid) {
        return mallUserMapper.selectOne(Wrappers.<MallUser>lambdaQuery()
                .eq(MallUser::getOpenid, openid)
                .last("limit 1"), false);
    }

    private MallUser buildWechatUser(String openid, String unionid, Long tenantId) {
        MallUser user = new MallUser();
        String account = "wx_" + openid;
        user.setAccount(account.length() > 32 ? account.substring(0, 32) : account);
        user.setPassword("");
        user.setOpenid(openid);
        user.setUnionid(unionid == null ? "" : unionid);
        user.setNickname("微信用户");
        user.setAvatar("");
        user.setNowMoney(BigDecimal.ZERO);
        user.setBrokeragePrice(BigDecimal.ZERO);
        user.setIntegral(0);
        user.setStatus(true);
        user.setSex(0);
        user.setCountry("CN");
        user.setSpreadCount(0);
        user.setPayCount(0);
        user.setIsPromoter(false);
        user.setIsLogoff(false);
        user.setUserType("mall-mini");
        user.setLoginType("wechat-mini");
        user.setTenantId(tenantId);
        return user;
    }

    private Long parseTenantId(String tenantIdStr) {
        if (StrUtil.isBlank(tenantIdStr)) {
            return null;
        }
        try {
            return Long.valueOf(tenantIdStr);
        } catch (NumberFormatException e) {
            log.warn("微信登录携带非法租户头: {}", tenantIdStr);
            return null;
        }
    }

    private record WechatSession(String openid, String unionid) {
    }
}
