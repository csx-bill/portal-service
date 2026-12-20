package com.bill.portal.mall.product.util;

import cn.hutool.json.JSONArray;
import cn.hutool.json.JSONUtil;
import com.bill.portal.common.core.exception.CheckedException;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 运费模板区域数据工具
 * <p>
 * 前端提交的一行区域数据：title 为「路径数组的 JSON 字符串」，形如 [[省cityId, 市cityId, 区cityId], [...] ]，
 * cityId 为英文逗号拼接的最后一级 cityId（全国为 all 或 0）。
 * 落库时每个城市一行，title 存该城市自己的路径 JSON 字符串。
 */
public final class FreightTitleUtil {

    private FreightTitleUtil() {
    }

    /**
     * 是否全国（cityId 为 all 或 0）
     */
    public static boolean isAll(String cityId) {
        return "all".equals(cityId) || "0".equals(cityId);
    }

    /**
     * 解析 title 为路径列表，每条路径为 [省cityId, 市cityId, 区cityId]
     */
    public static List<List<Integer>> parsePaths(String title) {
        List<List<Integer>> paths = new ArrayList<>();
        if (title == null || title.isBlank()) {
            return paths;
        }
        try {
            JSONArray array = JSONUtil.parseArray(title);
            for (int i = 0; i < array.size(); i++) {
                JSONArray path = array.getJSONArray(i);
                if (path == null) {
                    continue;
                }
                List<Integer> ids = new ArrayList<>();
                for (int j = 0; j < path.size(); j++) {
                    ids.add(path.getInt(j));
                }
                if (!ids.isEmpty()) {
                    paths.add(ids);
                }
            }
        } catch (Exception e) {
            throw new CheckedException("区域数据格式错误，请刷新后重试");
        }
        return paths;
    }

    /**
     * 路径末级 cityId 到该路径 JSON 字符串的映射
     */
    public static Map<Integer, String> cityTitleMap(List<List<Integer>> paths) {
        Map<Integer, String> cityMap = new HashMap<>();
        for (List<Integer> path : paths) {
            cityMap.put(path.get(path.size() - 1), JSONUtil.toJsonStr(path));
        }
        return cityMap;
    }

    /**
     * 解析英文逗号分隔的 cityId 串
     */
    public static List<Integer> parseCityIds(String cityId) {
        List<Integer> ids = new ArrayList<>();
        if (cityId == null || cityId.isBlank()) {
            return ids;
        }
        for (String s : cityId.split(",")) {
            String v = s.trim();
            if (!v.isEmpty()) {
                try {
                    ids.add(Integer.valueOf(v));
                } catch (NumberFormatException e) {
                    throw new CheckedException("城市ID数据异常，请刷新后重试");
                }
            }
        }
        return ids;
    }
}
