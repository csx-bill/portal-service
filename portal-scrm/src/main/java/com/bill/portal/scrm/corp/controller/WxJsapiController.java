package com.bill.portal.scrm.corp.controller;

import com.bill.portal.common.core.model.R;
import com.bill.portal.scrm.corp.strategy.WxCorpApiStrategy;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.constraints.NotBlank;
import lombok.RequiredArgsConstructor;
import me.chanjar.weixin.common.bean.WxJsapiSignature;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.Map;

/**
 * 企微 JS-SDK 签名（聊天侧边栏 H5 使用）。
 *
 * 侧边栏页面需先 wx.config + wx.agentConfig 才能调用
 * getContext / getCurExternalContact / getCurExternalChat / sendChatMessage /
 * selectExternalContact 等客户端接口；agentConfig 的签名由应用 jsapi_ticket
 * 对页面 URL 计算得出（wx-java-cp createJsapiSignature）。
 */
@Tag(name = "企微 JS-SDK 签名")
@Validated
@RestController
@RequestMapping("/scrm/cp/jsapi")
@RequiredArgsConstructor
public class WxJsapiController {

    private final WxCorpApiStrategy wxCorpApiStrategy;

    /** 自建应用的 agentId（agentConfig 需要；当前为 SELF 模式单应用配置） */
    @Value("${wx.cp.corps.xqt-scrm.agentId:}")
    private String agentId;

    @GetMapping("/config")
    @Operation(summary = "JS-SDK 签名", description = "按页面 URL 计算应用身份签名，返回 wx.agentConfig 所需参数")
    public R<Map<String, Object>> config(@NotBlank @RequestParam("corpId") String corpId,
                                         @NotBlank @RequestParam("url") String url) throws Exception {
        WxJsapiSignature sign = wxCorpApiStrategy.getWxCpService(corpId).createJsapiSignature(url);
        Map<String, Object> result = new HashMap<>();
        result.put("corpId", corpId);
        result.put("agentId", agentId);
        result.put("timestamp", sign.getTimestamp());
        result.put("nonceStr", sign.getNonceStr());
        result.put("signature", sign.getSignature());
        return R.success(result);
    }
}
