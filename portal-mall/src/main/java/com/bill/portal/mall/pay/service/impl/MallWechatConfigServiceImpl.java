package com.bill.portal.mall.pay.service.impl;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.bill.portal.mall.pay.entity.MallWechatConfig;
import com.bill.portal.mall.pay.mapper.MallWechatConfigMapper;
import com.bill.portal.mall.pay.req.MiniAppConfigSaveReq;
import com.bill.portal.mall.pay.req.WechatPayConfigSaveReq;
import com.bill.portal.mall.pay.service.IMallWechatConfigService;
import com.bill.portal.mall.pay.vo.MiniAppConfigVo;
import com.bill.portal.mall.pay.vo.WechatPayConfigVo;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.List;

/**
 * 商城微信配置 Service 实现：配置统一保存在数据库，由后台「商城配置」页面维护。
 */
@Service
public class MallWechatConfigServiceImpl extends ServiceImpl<MallWechatConfigMapper, MallWechatConfig>
        implements IMallWechatConfigService {

    @Override
    public MiniAppConfigVo getMiniAppConfig() {
        MallWechatConfig row = currentConfig();
        MiniAppConfigVo vo = new MiniAppConfigVo();
        vo.setMiniAppId(text(row == null ? null : row.getMiniAppId()));
        vo.setMiniAppSecret(text(row == null ? null : row.getMiniAppSecret()));
        vo.setSubscribeEnabled(bool(row == null ? null : row.getSubscribeEnabled()));
        vo.setTemplateOrderPaid(text(row == null ? null : row.getTemplateOrderPaid()));
        vo.setTemplateOrderShipped(text(row == null ? null : row.getTemplateOrderShipped()));
        vo.setTemplateOrderRefund(text(row == null ? null : row.getTemplateOrderRefund()));
        vo.setTemplateGroupResult(text(row == null ? null : row.getTemplateGroupResult()));
        String state = text(row == null ? null : row.getMiniprogramState());
        vo.setMiniprogramState(StringUtils.hasText(state) ? state : "formal");
        return vo;
    }

    @Override
    public void saveMiniAppConfig(MiniAppConfigSaveReq req) {
        MallWechatConfig row = currentConfig();
        boolean create = row == null;
        if (create) {
            row = new MallWechatConfig();
        }
        row.setMiniAppId(trim(req.getMiniAppId()));
        row.setMiniAppSecret(trim(req.getMiniAppSecret()));
        row.setSubscribeEnabled(Boolean.TRUE.equals(req.getSubscribeEnabled()));
        row.setTemplateOrderPaid(trim(req.getTemplateOrderPaid()));
        row.setTemplateOrderShipped(trim(req.getTemplateOrderShipped()));
        row.setTemplateOrderRefund(trim(req.getTemplateOrderRefund()));
        row.setTemplateGroupResult(trim(req.getTemplateGroupResult()));
        String state = trim(req.getMiniprogramState());
        row.setMiniprogramState(state.isEmpty() ? "formal" : state);
        if (create) {
            super.save(row);
        } else {
            super.updateById(row);
        }
    }

    @Override
    public WechatPayConfigVo getPayConfig() {
        MallWechatConfig row = currentConfig();
        WechatPayConfigVo vo = new WechatPayConfigVo();
        vo.setEnabled(bool(row == null ? null : row.getPayEnabled()));
        vo.setMchId(text(row == null ? null : row.getMchId()));
        vo.setApiV3Key(text(row == null ? null : row.getApiV3Key()));
        vo.setMerchantSerialNo(text(row == null ? null : row.getMerchantSerialNo()));
        vo.setPrivateKeyPath(text(row == null ? null : row.getPrivateKeyPath()));
        vo.setPlatformCertPath(text(row == null ? null : row.getPlatformCertPath()));
        return vo;
    }

    @Override
    public void savePayConfig(WechatPayConfigSaveReq req) {
        MallWechatConfig row = currentConfig();
        boolean create = row == null;
        if (create) {
            row = new MallWechatConfig();
        }
        row.setPayEnabled(Boolean.TRUE.equals(req.getEnabled()));
        row.setMchId(trim(req.getMchId()));
        row.setApiV3Key(trim(req.getApiV3Key()));
        row.setMerchantSerialNo(trim(req.getMerchantSerialNo()));
        row.setPrivateKeyPath(trim(req.getPrivateKeyPath()));
        row.setPlatformCertPath(trim(req.getPlatformCertPath()));
        if (create) {
            super.save(row);
        } else {
            super.updateById(row);
        }
    }

    private MallWechatConfig currentConfig() {
        List<MallWechatConfig> list = super.list(Wrappers.<MallWechatConfig>lambdaQuery()
                .orderByAsc(MallWechatConfig::getId)
                .last("limit 1"));
        return list.isEmpty() ? null : list.get(0);
    }

    private String text(String value) {
        return value == null ? "" : value;
    }

    private boolean bool(Boolean value) {
        return Boolean.TRUE.equals(value);
    }

    private String trim(String value) {
        return value == null ? "" : value.trim();
    }
}
