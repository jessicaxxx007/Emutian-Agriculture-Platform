package com.zz;

import java.util.Map;
import java.util.HashMap;
import java.io.IOException;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import com.sun.net.httpserver.HttpExchange;

public class BaseHandler {

    // 设置跨域响应头
    protected static void setCorsHeaders(HttpExchange exchange) {
        System.out.println("进入：" + exchange.getRequestURI().getPath());
        exchange.getResponseHeaders().set("Access-Control-Allow-Origin", "*");
        exchange.getResponseHeaders().set("Access-Control-Allow-Methods", "GET, POST, OPTIONS");
        exchange.getResponseHeaders().set("Access-Control-Allow-Headers", "Content-Type");
        exchange.getResponseHeaders().set("Content-Type", "application/json; charset=utf-8");
    }

    // 发送响应
    protected static void sendResponse(HttpExchange exchange, int status, String response) throws IOException {
        sendResponse(exchange, status, response.getBytes(StandardCharsets.UTF_8));
    }

    // 发送响应
    protected static void sendResponse(HttpExchange exchange, int status, byte[] data) throws IOException {
        exchange.sendResponseHeaders(status, data.length);
        try (OutputStream os = exchange.getResponseBody()) {
            os.write(data);
        } finally {
            exchange.close();
        }
    }

    protected static String success(String message) {
        return reportResponse(true, message, null);
    }

    protected static String success(String message, Object data) {
        return reportResponse(true, message, data);
    }

    protected static String error(String message) {
        return reportResponse(false, message, null);
    }

    private static String reportResponse(boolean success, String message, Object data) {
        Map<String, Object> responseMap = new HashMap<>();
        responseMap.put("success", success); // 公共字段：响应状态
        responseMap.put("message", message); // 公共字段：提示信息
        if (data != null) {
            responseMap.put("data", data); // 可选字段：额外数据
        }
        return JsonUtils.toJson(responseMap);
    }

    protected Map<String, String> parseQueryString(String query) {
        Map<String, String> params = new java.util.HashMap<>();
        if (query == null || query.isEmpty()) {
            return params;
        }
        String[] pairs = query.split("&");
        for (String pair : pairs) {
            String[] keyValue = pair.split("=");
            if (keyValue.length == 2) {
                params.put(keyValue[0], keyValue[1]);
            }
        }
        return params;
    }
}
