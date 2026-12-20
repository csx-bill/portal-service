package com.bill.portal.mall.user.auth;

import cn.dev33.satoken.context.model.SaRequest;
import cn.dev33.satoken.oauth2.SaOAuth2Manager;
import cn.dev33.satoken.oauth2.error.SaOAuth2ErrorCode;
import cn.dev33.satoken.oauth2.exception.SaOAuth2Exception;
import cn.dev33.satoken.oauth2.granttype.handler.SaOAuth2GrantTypeHandlerInterface;
import cn.dev33.satoken.oauth2.data.model.AccessTokenModel;
import cn.dev33.satoken.oauth2.data.model.request.RequestAuthModel;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.bill.portal.common.core.exception.CheckedException;
import com.bill.portal.common.core.tenant.TenantBroker;
import com.bill.portal.mall.marketing.service.IMallCouponUserService;
import com.bill.portal.mall.user.entity.MallUser;
import com.bill.portal.mall.user.mapper.MallUserMapper;
import com.bill.portal.mall.user.sms.MallSmsService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 商城用户短信验证码登录 / 自动注册 grant（grant_type = mall_sms）。
 * <p>
 * 手机号不存在时自动创建账号（无密码，后续可通过找回密码设置密码），
 * 并自动发放新人券。
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class MallSmsGrantTypeHandler implements SaOAuth2GrantTypeHandlerInterface {

    public static final String GRANT_TYPE = "mall_sms";

    private final MallUserMapper mallUserMapper;
    private final MallSmsService smsService;
    private final IMallCouponUserService couponUserService;

    @Override
    public String getHandlerGrantType() {
        return GRANT_TYPE;
    }

    @Override
    public AccessTokenModel getAccessToken(SaRequest req, String clientId, List<String> scopes) {
        String phone = req.getParamNotNull("phone").trim();
        String code = req.getParamNotNull("code");
        Long tenantId = parseTenantId(req.getHeader("X-Tenant-Id"));
        try {
            smsService.verifyCode(phone, "login", code);
        } catch (CheckedException e) {
            throw (new SaOAuth2Exception(e.getMessage())).setCode(SaOAuth2ErrorCode.CODE_30161);
        }

        MallUser user = tenantId == null
                ? findByPhone(phone)
                : TenantBroker.applyAs(tenantId, id -> findByPhone(phone));
        if (user == null) {
            MallUser created = buildSmsUser(phone, tenantId);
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
                log.warn("短信登录新用户发放新人券失败，userId={}：{}", created.getId(), e.getMessage());
            }
            user = created;
        }
        if (!Boolean.TRUE.equals(user.getStatus())) {
            throw (new SaOAuth2Exception("此账号被禁用")).setCode(SaOAuth2ErrorCode.CODE_30161);
        }
        if (Boolean.TRUE.equals(user.getIsLogoff())) {
            throw (new SaOAuth2Exception("此账号已注销")).setCode(SaOAuth2ErrorCode.CODE_30161);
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
            extraData.put("username", loginUser.getPhone());
            extraData.put("nickname", loginUser.getNickname());
            atm.extraData = extraData;
        });
    }

    private MallUser findByPhone(String phone) {
        return mallUserMapper.selectOne(Wrappers.<MallUser>lambdaQuery()
                .eq(MallUser::getPhone, phone)
                .last("limit 1"));
    }

    private MallUser buildSmsUser(String phone, Long tenantId) {
        MallUser user = new MallUser();
        user.setPhone(phone);
        user.setAccount(phone);
        user.setPassword("");
        user.setNickname("用户" + (phone.length() >= 4 ? phone.substring(phone.length() - 4) : phone));
        user.setAvatar("");
        user.setNowMoney(BigDecimal.ZERO);
        user.setBrokeragePrice(BigDecimal.ZERO);
        user.setIntegral(0);
        user.setGrowth(0);
        user.setStatus(true);
        user.setSex(0);
        user.setCountry("CN");
        user.setSpreadCount(0);
        user.setPayCount(0);
        user.setIsPromoter(false);
        user.setIsLogoff(false);
        user.setUserType("mall-mini");
        user.setLoginType("sms");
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
            log.warn("短信登录携带非法租户头: {}", tenantIdStr);
            return null;
        }
    }
}
