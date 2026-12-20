package com.bill.portal.mall.user.controller;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.bill.portal.common.core.exception.CheckedException;
import com.bill.portal.common.core.model.R;
import com.bill.portal.mall.marketing.service.IMallCouponUserService;
import com.bill.portal.mall.user.entity.MallUser;
import com.bill.portal.mall.user.mapper.MallUserMapper;
import com.bill.portal.mall.user.req.PasswordResetReq;
import com.bill.portal.mall.user.req.SmsRegisterReq;
import com.bill.portal.mall.user.req.SmsSendReq;
import com.bill.portal.mall.user.sms.MallSmsService;
import com.bill.portal.mall.user.vo.SmsSendVo;
import cn.dev33.satoken.secure.BCrypt;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.util.StringUtils;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigDecimal;

/**
 * 商城小程序公开认证接口：短信验证码、注册、找回密码
 */
@Tag(name = "商城-小程序认证")
@Validated
@RestController
@RequestMapping("/mall/app/public/auth")
@RequiredArgsConstructor
public class MallAppAuthController {

    private final MallSmsService smsService;
    private final MallUserMapper userMapper;
    private final IMallCouponUserService couponUserService;

    @PostMapping("/sms/send")
    @Operation(summary = "发送短信验证码", description = "scene：login 登录 / register 注册 / reset 找回密码；60 秒频控")
    public R<SmsSendVo> sendSms(@Valid @RequestBody SmsSendReq req) {
        String mockCode = smsService.sendCode(req.getPhone(), req.getScene());
        SmsSendVo vo = new SmsSendVo();
        vo.setMockCode(mockCode);
        return R.success(vo);
    }

    @PostMapping("/sms/register")
    @Operation(summary = "短信验证码注册", description = "注册成功后可用手机号密码登录")
    public R<String> register(@Valid @RequestBody SmsRegisterReq req) {
        smsService.verifyCode(req.getPhone(), "register", req.getCode());
        long exists = userMapper.selectCount(Wrappers.<MallUser>lambdaQuery()
                .eq(MallUser::getPhone, req.getPhone().trim()));
        if (exists > 0) {
            throw new CheckedException("该手机号已注册");
        }
        MallUser user = new MallUser();
        user.setPhone(req.getPhone().trim());
        user.setAccount(req.getPhone().trim());
        user.setPassword(BCrypt.hashpw(req.getPassword(), BCrypt.gensalt()));
        String nickname = req.getNickname() == null ? "" : req.getNickname().trim();
        user.setNickname(StringUtils.hasText(nickname) ? nickname : defaultNickname(req.getPhone()));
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
        userMapper.insert(user);
        couponUserService.grantNewUserCoupons(user.getId());
        return R.success(String.valueOf(user.getId()));
    }

    @PostMapping("/password/reset")
    @Operation(summary = "验证码找回密码")
    public R<Boolean> resetPassword(@Valid @RequestBody PasswordResetReq req) {
        smsService.verifyCode(req.getPhone(), "reset", req.getCode());
        MallUser user = userMapper.selectOne(Wrappers.<MallUser>lambdaQuery()
                .eq(MallUser::getPhone, req.getPhone().trim())
                .last("limit 1"));
        if (user == null) {
            throw new CheckedException("该手机号尚未注册");
        }
        user.setPassword(BCrypt.hashpw(req.getPassword(), BCrypt.gensalt()));
        userMapper.updateById(user);
        return R.success(true);
    }

    private String defaultNickname(String phone) {
        String value = phone == null ? "" : phone.trim();
        return "用户" + (value.length() >= 4 ? value.substring(value.length() - 4) : value);
    }
}
