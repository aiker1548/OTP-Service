package com.promo.service;

import com.promo.dao.OtpCodeDAO;
import com.promo.dao.OtpConfigDAO;
import com.promo.dao.UserDAO;
import com.promo.model.User;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class AdminService {
    private static final Logger logger = LogManager.getLogger(AdminService.class);
    private final UserDAO userDAO = new UserDAO();
    private final OtpConfigDAO otpConfigDAO = new OtpConfigDAO();
    private final OtpCodeDAO otpCodeDAO = new OtpCodeDAO();

    public Map<String, Object> updateOtpConfig(int codeLength, int ttlSeconds) {
        Map<String, Object> result = new HashMap<>();

        if (codeLength < 4 || codeLength > 10) {
            result.put("success", false);
            result.put("message", "Code length must be between 4 and 10");
            return result;
        }

        if (ttlSeconds < 60 || ttlSeconds > 3600) {
            result.put("success", false);
            result.put("message", "TTL must be between 60 and 3600 seconds");
            return result;
        }

        boolean updated = otpConfigDAO.updateConfig(codeLength, ttlSeconds);
        if (updated) {
            result.put("success", true);
            result.put("message", "OTP configuration updated successfully");
            result.put("codeLength", codeLength);
            result.put("ttlSeconds", ttlSeconds);
            logger.info("OTP config updated: codeLength={}, ttlSeconds={}", codeLength, ttlSeconds);
        } else {
            result.put("success", false);
            result.put("message", "Failed to update OTP configuration");
            logger.error("Failed to update OTP config");
        }

        return result;
    }

    public Map<String, Object> getAllNonAdminUsers() {
        Map<String, Object> result = new HashMap<>();

        try {
            List<User> users = userDAO.getAllNonAdmins();
            List<Map<String, Object>> userList = new ArrayList<>();

            for (User user : users) {
                Map<String, Object> userData = new HashMap<>();
                userData.put("id", user.getId());
                userData.put("login", user.getLogin());
                userData.put("role", user.getRole().toString());
                userData.put("createdAt", user.getCreatedAt().toString());
                userList.add(userData);
            }

            result.put("success", true);
            result.put("users", userList);
            result.put("count", users.size());
            logger.info("Retrieved {} non-admin users", users.size());
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", "Failed to retrieve users");
            logger.error("Error retrieving users", e);
        }

        return result;
    }

    public Map<String, Object> deleteUser(int userId) {
        Map<String, Object> result = new HashMap<>();

        if (userDAO.findById(userId).isEmpty()) {
            result.put("success", false);
            result.put("message", "User not found");
            return result;
        }

        // Delete OTP codes associated with the user
        otpCodeDAO.deleteByUserId(userId);

        // Delete the user
        boolean deleted = userDAO.deleteById(userId);
        if (deleted) {
            result.put("success", true);
            result.put("message", "User and associated OTP codes deleted successfully");
            logger.info("User deleted: {}", userId);
        } else {
            result.put("success", false);
            result.put("message", "Failed to delete user");
            logger.error("Failed to delete user: {}", userId);
        }

        return result;
    }
}
