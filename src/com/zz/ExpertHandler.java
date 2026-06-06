package com.zz;

import java.util.List;
import java.util.Map;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import com.sun.net.httpserver.HttpHandler;
import com.sun.net.httpserver.HttpExchange;

public class ExpertHandler extends BaseHandler implements HttpHandler {
    @Override
    public void handle(HttpExchange exchange) throws IOException {
        setCorsHeaders(exchange);

        // 解析请求路径，分发不同功能
        String path = exchange.getRequestURI().getPath();
        try {
            if (path.startsWith("/api/expert/pendingQuestions")) {
                handleGetPendingQuestions(exchange);
            } else if (path.startsWith("/api/expert/answeredQuestions")) {
                handleGetAnsweredQuestions(exchange);
            } else if (path.startsWith("/api/expert/allQuestions")) {
                handleGetAllQuestions(exchange);
            } else if (path.startsWith("/api/expert/answerQuestion")) {
                handleSubmitAnswer(exchange);
            } else {
                // 路径或方法不支持
                sendResponse(exchange, 404, error("接口不存在"));
            }
        } catch (Exception e) {
            sendResponse(exchange, 500, error("服务器内部错误：" + e.getMessage()));
            e.printStackTrace();
        }
    }

    // 1. 获取待回答问题
    private void handleGetPendingQuestions(HttpExchange exchange) throws IOException {
        String expertIdStr = exchange.getRequestURI().getQuery().split("=")[1];
        if (expertIdStr == null || expertIdStr.isEmpty()) {
            sendResponse(exchange, 400, error("专家ID不能为空"));
            return;
        }
        int expertId = Integer.parseInt(expertIdStr);
        List<Question> pendingQuestions = QuestionDao.getPendingQuestionsByExpertId(expertId);
        sendResponse(exchange, 200, success("获取待回答问题成功", pendingQuestions));
    }

    // 2. 获取已回答问题
    private void handleGetAnsweredQuestions(HttpExchange exchange) throws IOException {
        String expertIdStr = exchange.getRequestURI().getQuery().split("=")[1];
        if (expertIdStr == null || expertIdStr.isEmpty()) {
            sendResponse(exchange, 400, error("专家ID不能为空"));
            return;
        }
        int expertId = Integer.parseInt(expertIdStr);
        List<Question> myAnswers = QuestionDao.getAnsweredQuestionsByExpertId(expertId);
        sendResponse(exchange, 200, success("获取已回答问题成功", myAnswers));
    }

    // 3. 获取全部问题
    private void handleGetAllQuestions(HttpExchange exchange) throws IOException {
        List<Question> allQuestions = QuestionDao.getAllQuestions();
        sendResponse(exchange, 200, success("获取全部问题成功", allQuestions));
    }

    // 4. 提交回答
    private void handleSubmitAnswer(HttpExchange exchange) throws IOException {
        String json = new String(exchange.getRequestBody().readAllBytes(), StandardCharsets.UTF_8);
        Map<String, Object> answerData = JsonUtils.toObject(json, Map.class);

        // 验证必填参数
        if (!answerData.containsKey("questionId") || !answerData.containsKey("expertId")
                || !answerData.containsKey("answerContent")) {
            sendResponse(exchange, 400, error("问题ID、专家ID和回答内容不能为空"));
            return;
        }

        // 转换参数类型
        int questionId = Integer.parseInt(answerData.get("questionId").toString());
        int expertId = Integer.parseInt(answerData.get("expertId").toString());
        String answerContent = answerData.get("answerContent").toString().trim();

        if (answerContent.isEmpty()) {
            sendResponse(exchange, 400, error("回答内容不能为空"));
            return;
        }
        boolean submitSuccess = QuestionDao.submitAnswer(questionId, expertId, answerContent);
        if (submitSuccess) {
            sendResponse(exchange, 200, success("回答提交成功"));
        } else {
            sendResponse(exchange, 500, error("回答提交失败，请重试"));
        }
    }

}
