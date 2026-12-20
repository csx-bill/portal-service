package com.bill.portal.mall.decorate.service.impl;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.bill.portal.mall.decorate.entity.MallDecorateSplash;
import com.bill.portal.mall.decorate.mapper.MallDecorateSplashMapper;
import com.bill.portal.mall.decorate.req.DecorateSplashReq;
import com.bill.portal.mall.decorate.service.IMallDecorateSplashService;
import com.bill.portal.mall.decorate.vo.DecorateSplashVo;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;

/**
 * 开屏广告 Service 实现
 */
@Service
public class MallDecorateSplashServiceImpl extends ServiceImpl<MallDecorateSplashMapper, MallDecorateSplash>
        implements IMallDecorateSplashService {

    @Override
    public DecorateSplashVo get() {
        MallDecorateSplash splash = super.getOne(Wrappers.<MallDecorateSplash>lambdaQuery()
                .last("limit 1"), false);
        DecorateSplashVo vo = new DecorateSplashVo();
        if (splash == null) {
            vo.setStatus(false);
            vo.setShowTime(15);
            vo.setShowInterval(1);
            vo.setAds(new ArrayList<>());
            return vo;
        }
        vo.setStatus(splash.getStatus());
        vo.setShowTime(splash.getShowTime());
        vo.setShowInterval(splash.getShowInterval());
        vo.setAds(splash.getAds() == null ? new ArrayList<>() : splash.getAds());
        return vo;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void save(DecorateSplashReq req) {
        MallDecorateSplash splash = super.getOne(Wrappers.<MallDecorateSplash>lambdaQuery()
                .last("limit 1"), false);
        boolean isNew = splash == null;
        if (isNew) {
            splash = new MallDecorateSplash();
        }
        splash.setStatus(req.getStatus());
        splash.setShowTime(req.getShowTime());
        splash.setShowInterval(req.getShowInterval());
        splash.setAds(req.getAds() == null ? new ArrayList<>() : req.getAds());
        if (isNew) {
            super.save(splash);
        } else {
            super.updateById(splash);
        }
    }
}
