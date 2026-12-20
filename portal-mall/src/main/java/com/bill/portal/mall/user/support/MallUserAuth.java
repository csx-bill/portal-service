package com.bill.portal.mall.user.support;

import cn.dev33.satoken.stp.StpUtil;
import com.bill.portal.common.core.client.ClientContextHolder;
import com.bill.portal.common.core.exception.CheckedException;

/**
 * 商城用户侧接口的登录态解析：登录令牌必须是 mall-mini 客户端签发，
 * loginId 即 mall_user.id（与 sys_user 同雪花空间但互不重叠，管理端令牌在此被拒）。
 */
public final class MallUserAuth {

    /** 商城买家客户端标识 */
    public static final String MALL_CLIENT_ID = "mall-mini";

    private MallUserAuth() {
    }

    /**
     * 当前登录的商城用户 id；非商城客户端或未登录直接拒绝
     */
    public static Long currentUserId() {
        String clientId = ClientContextHolder.getClientId();
        if (!MALL_CLIENT_ID.equals(clientId)) {
            throw new CheckedException("当前客户端无权访问商城用户接口");
        }
        if (!StpUtil.isLogin()) {
            throw new CheckedException("请先登录");
        }
        return StpUtil.getLoginIdAsLong();
    }
}