package com.bill.portal.mall.decorate.util;

import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Component;
import org.springframework.util.StreamUtils;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;

/**
 * 内置的默认主题模板：每个页面一份 JSON 文件，放在 classpath 的 decorate/default-theme/ 下
 */
@Component
public class DecorateDefaultTemplate {

    private static final String DIR = "decorate/default-theme/";

    private final Map<String, String> pages = new HashMap<>();

    public DecorateDefaultTemplate() {
        for (String type : DecoratePageTypes.THEME_TYPES) {
            pages.put(type, read(type));
        }
    }

    /**
     * 指定页面的默认数据（JSON 原文）
     */
    public String data(String type) {
        return pages.get(type);
    }

    private String read(String type) {
        ClassPathResource resource = new ClassPathResource(DIR + type + ".json");
        try (InputStream in = resource.getInputStream()) {
            return StreamUtils.copyToString(in, StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new IllegalStateException("缺少默认主题模板：" + DIR + type + ".json", e);
        }
    }
}
