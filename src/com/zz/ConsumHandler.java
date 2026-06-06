package com.zz;

import java.util.List;
import java.util.Map;
import java.io.IOException;

import com.sun.net.httpserver.HttpHandler;
import com.sun.net.httpserver.HttpExchange;

public class ConsumHandler extends BaseHandler implements HttpHandler {
    @Override
    public void handle(HttpExchange exchange) throws IOException {
        setCorsHeaders(exchange);
        String path = exchange.getRequestURI().getPath();
        try {
            if (path.startsWith("/api/consum/getProduct")) {
                handleGetProducts(exchange);
            } else if (path.startsWith("/api/consum/farmers")) {
                handleGetFarmers(exchange);
            } else {
                sendResponse(exchange, 404, error("接口不存在"));
            }
        } catch (IOException e) {
            sendResponse(exchange, 500, error("服务器内部错误：" + e.getMessage()));
            e.printStackTrace();
        }
    }

    // 获取农产品
    private void handleGetProducts(HttpExchange exchange) throws IOException {
        try {
            String query = exchange.getRequestURI().getQuery();
            Map<String, String> params = parseQueryString(query);
            int page = params.containsKey("page") ? Integer.parseInt(params.get("page")) : 1;
            int pageSize = params.containsKey("pageSize") ? Integer.parseInt(params.get("pageSize")) : 10;
            String keyword = params.getOrDefault("keyword", "");
            PageResult<Product> products = ProductDao.getProductsByPage(page, pageSize, keyword);
            System.out.println(products);
            sendResponse(exchange, 200, success("获取农产品成功", products));
        } catch (Exception e) {
            sendResponse(exchange, 500, error("获取农产品失败：" + e.getMessage()));
        }
    }

    // 获取农民列表
    private void handleGetFarmers(HttpExchange exchange) throws IOException {
        try {
            String query = exchange.getRequestURI().getQuery();
            Map<String, String> params = parseQueryString(query);
            int page = params.containsKey("page") ? Integer.parseInt(params.get("page")) : 1;
            int pageSize = params.containsKey("pageSize") ? Integer.parseInt(params.get("pageSize")) : 10;
            String keyword = params.getOrDefault("keyword", "");
            PageResult<User> farmers = UserDao.getFarmersByPage(page, pageSize, keyword);
            sendResponse(exchange, 200, success("获取农民列表成功", farmers));
        } catch (Exception e) {
            sendResponse(exchange, 500, error("获取农民列表失败：" + e.getMessage()));
        }
    }
}
