package com.bill.portal.scrm.media.controller;

import com.bill.portal.common.core.model.R;
import com.bill.portal.scrm.service.IWxMediaService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

/**
 * 企微临时素材（侧边栏发送用）。
 *
 * 聊天侧边栏 H5 发送图片/视频/文件到会话时，需要先换取企微临时素材
 * media_id（wx.invoke sendChatMessage 只接受 media_id）。已有
 * IWxMediaService 仅被群发/朋友圈/欢迎语发送流程内部调用，这里补一个
 * 前端可达的入口：按资源 URL 换取 media_id。
 */
@Tag(name = "企微临时素材")
@Validated
@RestController
@RequestMapping("/scrm/media")
@AllArgsConstructor
public class WxMediaController {

    private final IWxMediaService wxMediaService;

    /**
     * 请求体（字段较少，直接用 Map 接收并校验，避免单用途 DTO）
     */
    public record TmpMediaReq(String corpId, String mediaType, String filename, String url) {
    }

    @PostMapping("/tmp-media")
    @Operation(summary = "URL 换取临时素材 media_id",
            description = "按资源地址上传为企微临时素材（mediaType：image/video/file），返回 media_id 供 sendChatMessage 使用")
    public R<Map<String, String>> tmpMedia(@RequestBody TmpMediaReq req) throws Exception {
        if (req == null || isBlank(req.corpId()) || isBlank(req.mediaType()) || isBlank(req.url())) {
            return R.fail(400, "corpId/mediaType/url 不能为空");
        }
        String filename = isBlank(req.filename()) ? "media" : req.filename();
        String mediaId = wxMediaService.uploadTmpMedia(req.corpId(), req.mediaType(), filename, req.url());
        return R.success(Map.of("mediaId", mediaId == null ? "" : mediaId));
    }

    private static boolean isBlank(String value) {
        return value == null || value.isBlank();
    }
}
