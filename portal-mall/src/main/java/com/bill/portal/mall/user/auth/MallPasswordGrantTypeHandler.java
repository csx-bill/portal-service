package com.bill.portal.mall.user.auth;

import cn.dev33.satoken.oauth2.SaOAuth2Manager;
import cn.dev33.satoken.oauth2.error.SaOAuth2ErrorCode;
import cn.dev33.satoken.oauth2.exception.SaOAuth2Exception;
import cn.dev33.satoken.oauth2.granttype.handler.SaOAuth2GrantTypeHandlerInterface;
import cn.dev33.satoken.oauth2.data.model.AccessTokenModel;
import cn.dev33.satoken.oauth2.data.model.request.RequestAuthModel;
import cn.dev33.satoken.secure.BCrypt;
import cn.hutool.core.util.StrUtil;
import com.bill.portal.common.core.tenant.TenantBroker;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.bill.portal.mall.user.entity.MallUser;
import com.bill.portal.mall.user.mapper.MallUserMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 商城用户密码登录 grant（grant_type = mall_password）
 * <p>
 * 仅供 allow_grant_types 声明 mall_password 的客户端（mall-mini）使用；
 * 按 X-Tenant-Id 头路由租户查询（/oauth2/** 不走租户拦截器，这里自行设置上下文）；
 * loginId = mall_user.id（与 sys_user 同为雪花 ID，实际不碰撞）；
 * 买家令牌无 RBAC 行，管理端接口全部 fail-closed。
 * <p>
 * username = 手机号，password 明文（BCrypt 校验）。
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class MallPasswordGrantTypeHandler implements SaOAuth2GrantTypeHandlerInterface {

    /** 本 grant 的授权类型标识 */
    public static final String GRANT_TYPE = "mall_password";

    private final MallUserMapper mallUserMapper;

    @Override
    public String getHandlerGrantType() {
        return GRANT_TYPE;
    }

    @Override
    public AccessTokenModel getAccessToken(cn.dev33.satoken.context.model.SaRequest req,
                                           String clientId, List<String> scopes) {
        String phone = req.getParamNotNull("username");
        String password = req.getParamNotNull("password");
        Long tenantId = parseTenantId(req.getHeader("X-Tenant-Id"));

        MallUser user = tenantId == null
                ? findByPhone(phone)
                : TenantBroker.applyAs(tenantId, id -> findByPhone(phone));

        if (user == null) {
            throw (new SaOAuth2Exception("账号或密码错误")).setCode(SaOAuth2ErrorCode.CODE_30161);
        }
        if (!Boolean.TRUE.equals(user.getStatus())) {
            throw (new SaOAuth2Exception("此账号被禁用")).setCode(SaOAuth2ErrorCode.CODE_30161);
        }
        if (Boolean.TRUE.equals(user.getIsLogoff())) {
            throw (new SaOAuth2Exception("此账号已注销")).setCode(SaOAuth2ErrorCode.CODE_30161);
        }
        if (StrUtil.isBlank(user.getPassword())
                || !BCrypt.checkpw(password, user.getPassword())) {
            throw (new SaOAuth2Exception("账号或密码错误")).setCode(SaOAuth2ErrorCode.CODE_30161);
        }

        // 更新登录痕迹（租户上下文内）
        final MallUser loginUser = user;
        Runnable touch = () -> {
            MallUser update = new MallUser();
            update.setId(loginUser.getId());
            update.setLastLoginTime(LocalDateTime.now());
            update.setLastIp(req.getHeader("X-Forwarded-For") != null
                    ? req.getHeader("X-Forwarded-For").split(",")[0].trim()
                    : "");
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
            extraData.put("username", user.getPhone());
            extraData.put("nickname", user.getNickname());
            atm.extraData = extraData;
        });
    }

    private MallUser findByPhone(String phone) {
        return mallUserMapper.selectOne(Wrappers.<MallUser>lambdaQuery()
                .eq(MallUser::getPhone, phone)
                .last("limit 1"));
    }

    private Long parseTenantId(String tenantIdStr) {
        if (StrUtil.isBlank(tenantIdStr)) {
            return null;
        }
        try {
            return Long.valueOf(tenantIdStr);
        } catch (NumberFormatException e) {
            log.warn("登录请求携带非法租户头: {}", tenantIdStr);
            return null;
        }
    }
}
