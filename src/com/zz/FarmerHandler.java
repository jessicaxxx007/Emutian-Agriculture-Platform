package com.zz;

import java.util.List;
import java.util.Map;
import java.io.IOException;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.text.SimpleDateFormat;

import com.sun.net.httpserver.HttpHandler;
import com.sun.net.httpserver.HttpExchange;
import java.util.Date;

public class FarmerHandler extends BaseHandler implements HttpHandler {
    @Override
    public void handle(HttpExchange exchange) throws IOException {
        setCorsHeaders(exchange);
        String path = exchange.getRequestURI().getPath();
        try {
            if (path.startsWith("/api/farmer/myProducts")) {
                handleGetMyProducts(exchange);
            } else if (path.startsWith("/api/farmer/addProduct")) {
                handleAddProduct(exchange);
            } else if (path.startsWith("/api/farmer/delProduct")) {
                handleDelProduct(exchange);
            } else if (path.startsWith("/api/farmer/myQuestions")) {
                handleGetMyQuestions(exchange);
            } else if (path.startsWith("/api/farmer/submitQuestion")) {
                handleSubmitQuestion(exchange);
            } else if (path.startsWith("/api/farmer/getQuestions")) {
                handleGetAllQuestions(exchange);
            } else if (path.startsWith("/api/farmer/experts")) {
                handleGetAllExperts(exchange);
            } else {
                sendResponse(exchange, 404, error("接口不存在"));
            }
        } catch (Exception e) {
            sendResponse(exchange, 500, error("服务器内部错误：" + e.getMessage()));
            e.printStackTrace();
        }
    }

    // 获取我的农产品
    private void handleGetMyProducts(HttpExchange exchange) throws IOException {
        String farmerIdStr = exchange.getRequestURI().getQuery().split("=")[1];
        if (farmerIdStr == null || farmerIdStr.isEmpty()) {
            sendResponse(exchange, 400, error("农民ID不能为空"));
            return;
        }
        int farmerId = Integer.parseInt(farmerIdStr);
        List<Product> products = ProductDao.getProductsByFarmerId(farmerId);
        sendResponse(exchange, 200, success("获取我的农产品成功", products));
    }

    // 新增农产品
    private void handleAddProduct(HttpExchange exchange) throws IOException {
        String json = new String(exchange.getRequestBody().readAllBytes(), StandardCharsets.UTF_8);
        Map<String, Object> data = JsonUtils.toObject(json, Map.class);

        // 验证必填参数
        if (!data.containsKey("farmerId") || !data.containsKey("name") || !data.containsKey("price")
                || !data.containsKey("stock") || !data.containsKey("category")) {
            sendResponse(exchange, 400, error("必填参数缺失"));
            return;
        }

        // 转换参数
        Product product = new Product();
        product.setFarmerId(Integer.valueOf(data.get("farmerId").toString()));
        product.setName(data.get("name").toString().trim());
        product.setCategory(data.get("category").toString().trim());
        product.setPrice(new BigDecimal(data.get("price").toString()));
        product.setStock(Integer.valueOf(data.get("stock").toString()));
        product.setImage(data.getOrDefault("image", "").toString()); // 图片可选

        if (product.getName().isEmpty() || product.getPrice().compareTo(BigDecimal.ZERO) <= 0
                || product.getStock() < 0) {
            sendResponse(exchange, 400, error("参数格式错误"));
            return;
        }

        boolean success = ProductDao.addProduct(product);
        if (success) {
            sendResponse(exchange, 200, success("农产品上传成功"));
        } else {
            sendResponse(exchange, 500, error("农产品上传失败"));
        }
    }

    // 删除农产品
    private void handleDelProduct(HttpExchange exchange) throws IOException {
        String query = exchange.getRequestURI().getQuery();
        if (query == null || query.isEmpty()) {
            sendResponse(exchange, 400, error("删除缺少参数（productId和farmerId）"));
            return;
        }

        Map<String, String> params = parseQueryString(query);
        String productIdStr = params.get("productId");
        String farmerIdStr = params.get("farmerId");
        if (productIdStr == null || farmerIdStr == null ||
                !productIdStr.matches("\\d+") || !farmerIdStr.matches("\\d+")) {
            sendResponse(exchange, 400, error("删除参数格式错误"));
            return;
        }

        int productId = Integer.parseInt(productIdStr);
        int farmerId = Integer.parseInt(farmerIdStr);
        boolean deleteSuccess = ProductDao.delProductById(productId, farmerId);
        if (deleteSuccess) {
            sendResponse(exchange, 200, success("农产品删除成功"));
        } else {
            sendResponse(exchange, 404, error("农产品删除失败"));
        }
    }

    // 我的提问
    private void handleGetMyQuestions(HttpExchange exchange) throws IOException {
        String farmerIdStr = exchange.getRequestURI().getQuery().split("=")[1];
        if (farmerIdStr == null || farmerIdStr.isEmpty()) {
            sendResponse(exchange, 400, error("农民ID不能为空"));
            return;
        }
        int farmerId = Integer.parseInt(farmerIdStr);
        List<Question> questions = QuestionDao.getQuestionsByFarmerId(farmerId);
        sendResponse(exchange, 200, success("获取我的提问成功", questions));
    }

    // 提交问题
    private void handleSubmitQuestion(HttpExchange exchange) throws IOException {
        String json = new String(exchange.getRequestBody().readAllBytes(), StandardCharsets.UTF_8);
        Map<String, Object> data = JsonUtils.toObject(json, Map.class);

        if (!data.containsKey("farmerId") || !data.containsKey("title") || !data.containsKey("content")) {
            sendResponse(exchange, 400, error("提交提问失败：必填参数缺失（标题/内容）"));
            return;
        }
        Question question = new Question();
        question.setFarmerId(Integer.valueOf(data.get("farmerId").toString()));
        if (data.get("expertId") != null) {
            question.setExpertId(Integer.valueOf(data.get("expertId").toString()));
        }
        question.setTitle(data.get("title").toString().trim());
        question.setContent(data.get("content").toString().trim());
        question.setAnswerStatus(false);
        question.setCreateTime(new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(new Date()));
        boolean success = QuestionDao.addQuestion(question);
        if (success) {
            sendResponse(exchange, 200, success("提问提交成功，等待专家回复"));
        } else {
            sendResponse(exchange, 500, error("提问提交失败，请重试"));
        }
    }

    // 按照条件搜索问答
    private void handleGetAllQuestions(HttpExchange exchange) throws IOException {
        try {
            String query = exchange.getRequestURI().getQuery();
            Map<String, String> params = parseQueryString(query);
            String keyword = params.getOrDefault("keyword", "");
            String status = params.getOrDefault("status", "all");
            List<Question> questions = QuestionDao.getQuestionsByCondition(keyword, status);
            sendResponse(exchange, 200, success("查询成功", questions));
        } catch (Exception e) {
            sendResponse(exchange, 500, error("查询问题失败：" + e.getMessage()));
        }
    }

    // 获取专家列表
    private void handleGetAllExperts(HttpExchange exchange) throws IOException {
        List<User> experts = UserDao.getExpertUsers();
        sendResponse(exchange, 200, success("获取专家列表成功", experts));
    }

}