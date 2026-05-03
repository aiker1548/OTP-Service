package com.promo.handler;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import com.promo.service.AuthService;
import com.promo.util.HttpUtil;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.io.IOException;
import java.util.Map;

public class AuthHandler implements HttpHandler {
    private static final Logger logger = LogManager.getLogger(AuthHandler.class);
    private final AuthService authService = new AuthService();

    @Override
    public void handle(HttpExchange exchange) throws IOException {
        String method = exchange.getRequestMethod();
        String path = exchange.getRequestURI().getPath();

        logger.info("Auth request: {} {}", method, path);

        try {
            if ("POST".equals(method)) {
                String requestBody = HttpUtil.readRequestBody(exchange);
                Map<String, String> body = HttpUtil.parseJsonBody(requestBody);

                if (path.equals("/auth/register")) {
                    handleRegister(exchange, body);
                } else if (path.equals("/auth/login")) {
                    handleLogin(exchange, body);
                } else {
                    HttpUtil.sendError(exchange, 404, "Endpoint not found");
                    logger.warn("Unknown auth endpoint: {}", path);
                }
            } else {
                HttpUtil.sendError(exchange, 405, "Method not allowed");
                logger.warn("Invalid method for auth: {}", method);
            }
        } catch (Exception e) {
            logger.error("Error handling auth request", e);
            HttpUtil.sendError(exchange, 500, "Internal server error");
        }
    }

    private void handleRegister(HttpExchange exchange, Map<String, String> body) throws IOException {
        String login = body.get("login");
        String password = body.get("password");
        String role = body.getOrDefault("role", "USER");

        logger.info("Registration attempt: login={}", login);

        Map<String, Object> result = authService.register(login, password, role);
        int statusCode = (boolean) result.get("success") ? 201 : 400;

        HttpUtil.sendJson(exchange, statusCode, result);
    }

    private void handleLogin(HttpExchange exchange, Map<String, String> body) throws IOException {
        String login = body.get("login");
        String password = body.get("password");

        logger.info("Login attempt: login={}", login);

        Map<String, Object> result = authService.login(login, password);
        int statusCode = (boolean) result.get("success") ? 200 : 401;

        HttpUtil.sendJson(exchange, statusCode, result);
    }
}
