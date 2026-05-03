package com.promo.service;

import com.promo.dao.UserDAO;
import com.promo.model.User;
import com.promo.util.JwtUtil;
import com.promo.util.PasswordUtil;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

public class AuthService {
    private static final Logger logger = LogManager.getLogger(AuthService.class);
    private final UserDAO userDAO = new UserDAO();

    public Map<String, Object> register(String login, String password, String role) {
        Map<String, Object> result = new HashMap<>();

        if (login == null || login.isEmpty() || password == null || password.isEmpty()) {
            result.put("success", false);
            result.put("message", "Login and password are required");
            logger.warn("Registration attempt with empty credentials");
            return result;
        }

        if (userDAO.findByLogin(login).isPresent()) {
            result.put("success", false);
            result.put("message", "User already exists");
            logger.warn("Registration attempt with existing login: {}", login);
            return result;
        }

        User.Role userRole = "ADMIN".equalsIgnoreCase(role) ? User.Role.ADMIN : User.Role.USER;

        if (userRole == User.Role.ADMIN && userDAO.adminExists()) {
            result.put("success", false);
            result.put("message", "Admin already exists");
            logger.warn("Registration attempt of second admin");
            return result;
        }

        User newUser = new User();
        newUser.setLogin(login);
        newUser.setPasswordHash(PasswordUtil.hashPassword(password));
        newUser.setRole(userRole);
        newUser.setCreatedAt(LocalDateTime.now());

        int userId = userDAO.save(newUser);
        if (userId > 0) {
            result.put("success", true);
            result.put("message", "User registered successfully");
            result.put("userId", userId);
            logger.info("New user registered: {} with role: {}", login, userRole);
        } else {
            result.put("success", false);
            result.put("message", "Failed to register user");
            logger.error("Failed to save new user: {}", login);
        }

        return result;
    }

    public Map<String, Object> login(String login, String password) {
        Map<String, Object> result = new HashMap<>();

        Optional<User> userOpt = userDAO.findByLogin(login);
        if (userOpt.isEmpty()) {
            result.put("success", false);
            result.put("message", "Invalid credentials");
            logger.warn("Login attempt with non-existent user: {}", login);
            return result;
        }

        User user = userOpt.get();
        if (!PasswordUtil.verifyPassword(password, user.getPasswordHash())) {
            result.put("success", false);
            result.put("message", "Invalid credentials");
            logger.warn("Login attempt with wrong password for user: {}", login);
            return result;
        }

        String token = JwtUtil.generateToken(user);
        result.put("success", true);
        result.put("message", "Login successful");
        result.put("token", token);
        result.put("userId", user.getId());
        result.put("role", user.getRole().toString());

        logger.info("User logged in successfully: {}", login);
        return result;
    }
}
