package com.zz;

import com.sun.net.httpserver.HttpServer;
import com.sun.net.httpserver.HttpHandler;
import com.sun.net.httpserver.HttpExchange;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;

import java.net.InetSocketAddress;
import java.net.URL;
import java.util.List;
import java.util.Map;

public class Server {
    public static void main(String[] args) throws IOException {
        // 创建HTTP服务器，监听8080端口
        HttpServer server = HttpServer.create(new InetSocketAddress(8080), 0);

        // 注册请求处理器
        server.createContext("/", new HtmlHandler()); // 静态页面
        server.createContext("/api/register", new RegisterHandler()); // 注册接口
        server.createContext("/api/login", new LoginHandler()); // 登录接口
        server.createContext("/api/expert", new ExpertHandler()); // 专家
        server.createContext("/api/farmer", new FarmerHandler()); // 农民
        server.createContext("/api/consum", new ConsumHandler()); // 消费者
        server.createContext("/api/user", new UserHandler());

        // 启动服务器
        server.setExecutor(null);
        server.start();
        System.out.println("服务启动： http://localhost:8080");

        Runtime.getRuntime().addShutdownHook(new Thread(() -> server.stop(0)));
        // 阻塞主线程，避免程序退出
        try {
            Thread.currentThread().join();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    public static class HtmlHandler extends BaseHandler implements HttpHandler {
        private static final String STATIC_DIR = "race";

        @Override
        public void handle(HttpExchange exchange) throws IOException {

            exchange.getResponseHeaders().put("Content-Type", List.of("text/html;charset=UTF-8"));
            String requestPath = exchange.getRequestURI().getPath();
            if (requestPath.equals("/")) {
                requestPath = "/index.html";
            }
            String htmlPath = STATIC_DIR + requestPath;
             URL resourceUrl = ClassLoader.getSystemClassLoader().getResource("");
             System.out.println("类路径根目录实际位置：" + resourceUrl.getPath());
            try (InputStream is = ClassLoader.getSystemClassLoader().getResourceAsStream(htmlPath)) {
                if (is == null) {
                    sendResponse(exchange, 404, "页面不存在：" + requestPath);
                } else {
                    sendResponse(exchange, 200, is.readAllBytes());
                }

            } catch (IOException e) {
                sendResponse(exchange, 500, "服务器内部错误：" + e.getMessage());
            }
        }
    }

    public static class RegisterHandler extends BaseHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            setCorsHeaders(exchange);
            if (!"POST".equals(exchange.getRequestMethod())) {
                sendResponse(exchange, 405, error("只支持POST方法"));
                return;
            }
            String json = new String(exchange.getRequestBody().readAllBytes(), StandardCharsets.UTF_8);
            User user = JsonUtils.toObject(json, User.class);
            System.out.println("注册： " + user);
            // 验证用户名是否存在
            if (UserDao.isUsernameExists(user.getUsername())) {
                sendResponse(exchange, 200, error("用户名已存在！"));
                return;
            }
            UserDao.addUser(user);
            sendResponse(exchange, 200, success("注册成功"));
        }
    }

    public static class LoginHandler extends BaseHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            setCorsHeaders(exchange);
            if (!"POST".equals(exchange.getRequestMethod())) {
                sendResponse(exchange, 405, error("只支持POST方法"));
                return;
            }
            String json = new String(exchange.getRequestBody().readAllBytes(), StandardCharsets.UTF_8);
            Map<String, String> loginData = JsonUtils.toObject(json, Map.class);
            String username = loginData.getOrDefault("username", "");
            String password = loginData.getOrDefault("password", "");
            System.out.println("登录用户： " + username + " " + password);
            User user = UserDao.getUserByUsernameAndPassword(username, password);
            if (user == null) {
                sendResponse(exchange, 200, error("用户名或密码错误"));
                return;
            }
            sendResponse(exchange, 200, success("登录成功", user));
        }
    }

}
