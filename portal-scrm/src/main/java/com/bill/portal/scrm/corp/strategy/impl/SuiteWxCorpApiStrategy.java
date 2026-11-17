package com.bill.portal.scrm.corp.strategy.impl;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.bill.portal.scrm.core.annotation.ConditionalOnSuiteMode;
import com.bill.portal.scrm.corp.entity.WxCorpAuth;
import com.bill.portal.scrm.corp.service.IWxCorpAuthService;
import com.bill.portal.scrm.corp.strategy.WxCorpApiStrategy;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import me.chanjar.weixin.cp.api.WxCpService;
import me.chanjar.weixin.cp.api.impl.WxCpServiceImpl;
import me.chanjar.weixin.cp.config.impl.WxCpRedisTemplateConfigImpl;
import org.apache.commons.lang3.StringUtils;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;


/**
 * 服务商应用策略实现
 * 仅在 xqt.wx.mode=SUITE 时生效
 * <p>
 * 代开发应用的 access_token 与自建应用一致，使用标准 /cgi-bin/gettoken 获取，
 * secret 即授权时落库的永久授权码（permanent_code）。
 */
@Slf4j
@Component
@RequiredArgsConstructor
@ConditionalOnSuiteMode
public class SuiteWxCorpApiStrategy implements WxCorpApiStrategy {

    private final IWxCorpAuthService wxCorpAuthService;

    private final StringRedisTemplate stringRedisTemplate;

    /**
     * 已构建的企业级 WxCpService 实例缓存
     * token 缓存在 Redis 配置存储中按 corpId 隔离，实例复用安全；
     * secret 重置时必须调用 {@link #evictWxCpService(String)} 失效缓存
     */
    private final Map<String, WxCpService> serviceCache = new ConcurrentHashMap<>();

    @Override
    public WxCpService getWxCpService(String corpId) {
        if (StringUtils.isBlank(corpId)) {
            throw new IllegalArgumentException("服务商模式下必须指定企业 corpId");
        }
        return serviceCache.computeIfAbsent(corpId, this::buildWxCpService);
    }

    @Override
    public void evictWxCpService(String corpId) {
        if (serviceCache.remove(corpId) != null) {
            log.info("【服务商应用】企业级 WxCpService 缓存已失效: corpId={}", corpId);
        }
    }

    /**
     * 构建企业级 WxCpService：permanent_code 作为应用 secret 走标准 gettoken
     */
    private WxCpService buildWxCpService(String corpId) {
        WxCorpAuth wxCorpAuth = wxCorpAuthService.getOne(Wrappers.<WxCorpAuth>lambdaQuery().eq(WxCorpAuth::getCorpId, corpId));
        if (wxCorpAuth == null) {
            throw new IllegalArgumentException("企业[" + corpId + "]尚未授权入库，请先完成扫码授权");
        }
        if (StringUtils.isBlank(wxCorpAuth.getPermanentCode())) {
            throw new IllegalStateException("企业[" + corpId + "]授权记录缺少永久授权码（secret）");
        }
        WxCpRedisTemplateConfigImpl configStorage = new WxCpRedisTemplateConfigImpl(
                stringRedisTemplate
        );
        configStorage.setCorpId(corpId);
        configStorage.setAgentId(wxCorpAuth.getAgentId());
        configStorage.setCorpSecret(wxCorpAuth.getPermanentCode());
        WxCpServiceImpl service = new WxCpServiceImpl();
        service.setWxCpConfigStorage(configStorage);
        return service;
    }
}
