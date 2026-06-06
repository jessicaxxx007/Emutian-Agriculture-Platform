package com.zz;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import java.io.IOException;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.util.Map;

public class UserHandler extends BaseHandler implements HttpHandler {

    @Override
    public void handle(HttpExchange exchange) throws IOException {
        setCorsHeaders(exchange);
        String path = exchange.getRequestURI().getPath();
        try {
            if (path.startsWith("/api/user/current")) {
                handleGetCurrentUser(exchange);
            } else if (path.startsWith("/api/user/update")) {
                handleUpdateUser(exchange);
            } else {
                sendResponse(exchange, 404, error("接口不存在"));
            }
        } catch (Exception e) {
            sendResponse(exchange, 500, error("服务器内部错误：" + e.getMessage()));
            e.printStackTrace();
        }
    }

    // 获取当前登录用户信息
    private void handleGetCurrentUser(HttpExchange exchange) throws IOException {
        try {
            String userIdStr = exchange.getRequestURI().getQuery().split("=")[1];
            if (userIdStr == null || userIdStr.isEmpty()) {
                sendResponse(exchange, 400, error("农民ID不能为空"));
                return;
            }
            int currentUserId = Integer.parseInt(userIdStr);
            User user = UserDao.getUserById(currentUserId);
            if (user == null) {
                sendResponse(exchange, 404, error("用户不存在"));
                return;
            }
            user.setPassword(null);
            sendResponse(exchange, 200, success("获取用户信息成功", user));

        } catch (Exception e) {
            sendResponse(exchange, 500, error("获取用户信息失败：" + e.getMessage()));
        }
    }

    // 更新当前登录用户信息
    private void handleUpdateUser(HttpExchange exchange) throws IOException {
        try {
            System.out.println("kaishi    ==== ");
            String json = new String(exchange.getRequestBody().readAllBytes(), StandardCharsets.UTF_8);
            Map<String, Object> data = JsonUtils.toObject(json, Map.class);
            User user = new User();
            user.setUserId(Integer.parseInt(data.get("userId").toString()));
            user.setPhone(data.get("phone").toString().trim());
            user.setAddress(data.get("address").toString().trim());
            user.setSpecialty(data.get("specialty").toString().trim());
            user.setImage(data.get("image").toString().trim());
            boolean success = UserDao.updateUser(user);
            System.out.println(user);
            if (!success) {
                sendResponse(exchange, 404, error("更新失败"));
                return;
            }
            sendResponse(exchange, 200, success("更新成功"));

        } catch (Exception e) {
            sendResponse(exchange, 500, error("更新用户信息失败：" + e.getMessage()));
        }
    }

}