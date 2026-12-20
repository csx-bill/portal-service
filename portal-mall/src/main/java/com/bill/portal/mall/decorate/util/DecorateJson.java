package com.bill.portal.mall.decorate.util;

import cn.hutool.json.JSONUtil;
import com.bill.portal.common.core.exception.CheckedException;
import org.springframework.util.StringUtils;
import tools.jackson.core.JacksonException;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;
import tools.jackson.databind.node.ObjectNode;

/**
 * 装修页面 JSON 的校验与读取：只校验、只读取顶层的少量字段，页面数据始终按原文保存
 */
public final class DecorateJson {

    private static final JsonMapper MAPPER = JsonMapper.builder().build();

    private DecorateJson() {
    }

    /**
     * 要求是一段 JSON 对象原文，否则抛业务异常
     */
    public static void requireObject(String data, String what) {
        if (!StringUtils.hasText(data)) {
            throw new CheckedException(what + "不能为空");
        }
        JsonNode node;
        try {
            node = MAPPER.readTree(data);
        } catch (JacksonException e) {
            throw new CheckedException(what + "不是合法的 JSON");
        }
        if (!(node instanceof ObjectNode)) {
            throw new CheckedException(what + "必须是 JSON 对象");
        }
    }

    /**
     * 读取页面数据顶层的文本字段，读不到或解析失败时返回空串
     */
    public static String topText(String data, String field) {
        if (!StringUtils.hasText(data)) {
            return "";
        }
        try {
            return JSONUtil.parseObj(data).getStr(field, "");
        } catch (Exception e) {
            return "";
        }
    }
}
