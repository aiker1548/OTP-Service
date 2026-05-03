package com.promo.handler;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import com.promo.service.AdminService;
import com.promo.util.HttpUtil;
import com.promo.util.JwtUtil;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.io.IOException;
import java.util.Map;
import java.util.Optional;

public class AdminHandler implements HttpHandler {
    private static final Logger logger = LogManager.getLogger(AdminHandler.class);
    private final AdminService adminService = new AdminService();

    @Override
    public void handle(HttpExchange exchange) throws IOException {
        String method = exchange.getRequestMethod();
        String path = exchange.getRequestURI().getPath();

        logger.info("Admin request: {} {}", method, path);

        try {
            // Check authorization
            String token = HttpUtil.getAuthToken(exchange);
            if (token == null || !JwtUtil.validateToken(token)) {
                HttpUtil.sendError(exchange, 401, "Unauthorized: Invalid or missing token");
                logger.warn("Unauthorized admin request");
                return;
            }

            Optional<String> roleOpt = JwtUtil.getRoleFromToken(token);
            if (roleOpt.isEmpty() || !roleOpt.get().equals("ADMIN")) {
                HttpUtil.sendError(exchange, 403, "Forbidden: Admin access required");
                logger.warn("Non-admin user attempted admin operation");
                return;
            }

            if ("POST".equals(method)) {
                String requestBody = HttpUtil.readRequestBody(exchange);
                Map<String, String> body = HttpUtil.parseJsonBody(requestBody);

                if (path.equals("/admin/config/update")) {
                    handleUpdateConfig(exchange, body);
                } else {
                    HttpUtil.sendError(exchange, 404, "Endpoint not found");
                    logger.warn("Unknown admin endpoint: {}", path);
                }
            } else if ("GET".equals(method)) {
                if (path.equals("/admin/users")) {
                    handleGetUsers(exchange);
                } else {
                    HttpUtil.sendError(exchange, 404, "Endpoint not found");
                    logger.warn("Unknown admin endpoint: {}", path);
                }
            } else if ("DELETE".equals(method) && path.startsWith("/admin/users/")) {
                handleDeleteUser(exchange, path);
            } else {
                HttpUtil.sendError(exchange, 405, "Method not allowed");
                logger.warn("Invalid method for admin: {}", method);
            }
        } catch (Exception e) {
            logger.error("Error handling admin request", e);
            HttpUtil.sendError(exchange, 500, "Internal server error");
        }
    }

    private void handleUpdateConfig(HttpExchange exchange, Map<String, String> body) throws IOException {
        try {
            int codeLength = Integer.parseInt(body.get("codeLength"));
            int ttlSeconds = Integer.parseInt(body.get("ttlSeconds"));

            logger.info("Updating OTP config: codeLength={}, ttlSeconds={}", codeLength, ttlSeconds);

            Map<String, Object> result = adminService.updateOtpConfig(codeLength, ttlSeconds);
            int statusCode = (boolean) result.get("success") ? 200 : 400;

            HttpUtil.sendJson(exchange, statusCode, result);
        } catch (NumberFormatException e) {
            HttpUtil.sendError(exchange, 400, "Invalid parameters");
            logger.error("Invalid config parameters", e);
        }
    }

    private void handleGetUsers(HttpExchange exchange) throws IOException {
        logger.info("Retrieving all non-admin users");

        Map<String, Object> result = adminService.getAllNonAdminUsers();
        int statusCode = (boolean) result.get("success") ? 200 : 400;

        HttpUtil.sendJson(exchange, statusCode, result);
    }

    private void handleDeleteUser(HttpExchange exchange, String path) throws IOException {
        try {
            String[] parts = path.split("/");
            int userId = Integer.parseInt(parts[parts.length - 1]);

            logger.info("Deleting user: {}", userId);

            Map<String, Object> result = adminService.deleteUser(userId);
            int statusCode = (boolean) result.get("success") ? 200 : 400;

            HttpUtil.sendJson(exchange, statusCode, result);
        } catch (NumberFormatException e) {
            HttpUtil.sendError(exchange, 400, "Invalid user ID");
            logger.error("Invalid user ID format", e);
        }
    }
}
