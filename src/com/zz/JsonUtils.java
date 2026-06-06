package com.zz;

import java.util.List;
import java.util.Map;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.core.type.TypeReference;

public class JsonUtils {
    private static final ObjectMapper objectMapper = new ObjectMapper();

    // 转换Java对象
    public static <T> T toObject(String json, Class<T> clazz) {
        if (json == null || json.isEmpty()) {
            return null;
        }
        try {
            return objectMapper.readValue(json, clazz);
        } catch (Exception e) {
            System.err.println("JSON 转对象失败：" + e.getMessage());
            return null;
        }
    }

    // 转 List
    public static <T> List<T> toList(String json, Class<T> elementType) {
        if (json == null || json.isEmpty()) {
            return null;
        }
        try {
            // 构造 List<T> 类型的 TypeReference
            TypeReference<List<T>> typeReference = new TypeReference<List<T>>() {
            };
            return objectMapper.readValue(json, typeReference);
        } catch (Exception e) {
            System.err.println("JSON 转 List 失败：" + e.getMessage());
            return null;
        }
    }

    // 转 Map<String, Object>
    public static Map<String, Object> toMap(String json) {
        if (json == null || json.isEmpty()) {
            return null;
        }
        try {
            return objectMapper.readValue(json, new TypeReference<Map<String, Object>>() {
            });
        } catch (Exception e) {
            System.err.println("JSON 转 Map 失败：" + e.getMessage());
            return null;
        }
    }

    // 转 JSON
    public static String toJson(Object obj) {
        if (obj == null) {
            return null;
        }
        try {
            return objectMapper.writeValueAsString(obj);
        } catch (Exception e) {
            System.err.println("对象转 JSON 失败：" + e.getMessage());
            return null;
        }
    }

}
