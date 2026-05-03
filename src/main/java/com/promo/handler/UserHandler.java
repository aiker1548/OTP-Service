package com.promo.handler;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import com.promo.service.OtpService;
import com.promo.util.HttpUtil;
import com.promo.util.JwtUtil;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.io.IOException;
import java.util.Map;
import java.util.Optional;

public class UserHandler implements HttpHandler {
    private static final Logger logger = LogManager.getLogger(UserHandler.class);
    private final OtpService otpService = new OtpService();

    @Override
    public void handle(HttpExchange exchange) throws IOException {
        String method = exchange.getRequestMethod();
        String path = exchange.getRequestURI().getPath();

        logger.info("User request: {} {}", method, path);

        try {
            if ("POST".equals(method)) {
                String token = HttpUtil.getAuthToken(exchange);
                if (token == null || !JwtUtil.validateToken(token)) {
                    HttpUtil.sendError(exchange, 401, "Unauthorized: Invalid or missing token");
                    logger.warn("Unauthorized user request");
                    return;
                }

                Optional<Integer> userIdOpt = JwtUtil.getUserIdFromToken(token);
                if (userIdOpt.isEmpty()) {
                    HttpUtil.sendError(exchange, 401, "Unauthorized: Invalid token");
                    return;
                }

                int userId = userIdOpt.get();
                String requestBody = HttpUtil.readRequestBody(exchange);
                Map<String, String> body = HttpUtil.parseJsonBody(requestBody);

                if (path.equals("/user/otp/generate")) {
                    handleGenerateOtp(exchange, userId);
                } else if (path.equals("/user/otp/validate")) {
                    handleValidateOtp(exchange, userId, body);
                } else {
                    HttpUtil.sendError(exchange, 404, "Endpoint not found");
                    logger.warn("Unknown user endpoint: {}", path);
                }
            } else {
                HttpUtil.sendError(exchange, 405, "Method not allowed");
                logger.warn("Invalid method for user: {}", method);
            }
        } catch (Exception e) {
            logger.error("Error handling user request", e);
            HttpUtil.sendError(exchange, 500, "Internal server error");
        }
    }

    private void handleGenerateOtp(HttpExchange exchange, int userId) throws IOException {
        logger.info("Generating OTP for user: {}", userId);

        Map<String, Object> result = otpService.generateOtpCode(userId);
        int statusCode = (boolean) result.get("success") ? 200 : 400;

        HttpUtil.sendJson(exchange, statusCode, result);
    }

    private void handleValidateOtp(HttpExchange exchange, int userId, Map<String, String> body) throws IOException {
        String code = body.get("code");

        if (code == null || code.isEmpty()) {
            HttpUtil.sendError(exchange, 400, "Code is required");
            logger.warn("Validation attempt without code");
            return;
        }

        logger.info("Validating OTP for user: {}", userId);

        Map<String, Object> result = otpService.validateOtpCode(userId, code);
        int statusCode = (boolean) result.get("success") ? 200 : 400;

        HttpUtil.sendJson(exchange, statusCode, result);
    }
}
