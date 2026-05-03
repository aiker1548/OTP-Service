package com.promo.service;

import com.promo.dao.OtpCodeDAO;
import com.promo.dao.OtpConfigDAO;
import com.promo.dao.UserDAO;
import com.promo.model.OtpCode;
import com.promo.model.OtpConfig;
import com.promo.model.User;
import com.promo.util.OtpGenerator;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

public class OtpService {
    private static final Logger logger = LogManager.getLogger(OtpService.class);
    private final OtpCodeDAO otpCodeDAO = new OtpCodeDAO();
    private final OtpConfigDAO otpConfigDAO = new OtpConfigDAO();
    private final UserDAO userDAO = new UserDAO();

    public Map<String, Object> generateOtpCode(int userId) {
        Map<String, Object> result = new HashMap<>();

        Optional<User> userOpt = userDAO.findById(userId);
        if (userOpt.isEmpty()) {
            result.put("success", false);
            result.put("message", "User not found");
            return result;
        }

        Optional<OtpConfig> configOpt = otpConfigDAO.getConfig();
        if (configOpt.isEmpty()) {
            result.put("success", false);
            result.put("message", "OTP configuration not found");
            return result;
        }

        User user = userOpt.get();
        OtpConfig config = configOpt.get();

        String code = OtpGenerator.generateCode(config.getCodeLength());
        String operationId = UUID.randomUUID().toString();

        OtpCode otpCode = new OtpCode();
        otpCode.setUserId(userId);
        otpCode.setOperationId(operationId);
        otpCode.setCode(code);
        otpCode.setStatus(OtpCode.Status.ACTIVE);
        otpCode.setCreatedAt(LocalDateTime.now());
        otpCode.setExpiresAt(LocalDateTime.now().plusSeconds(config.getTtlSeconds()));

        int otpId = otpCodeDAO.save(otpCode);
        if (otpId > 0) {
            // Save to file
            OtpGenerator.saveCodeToFile(code, user.getLogin(), operationId);

            result.put("success", true);
            result.put("message", "OTP code generated and saved to file");
            result.put("code", code);
            result.put("operationId", operationId);
            result.put("expiresIn", config.getTtlSeconds());

            logger.info("OTP code generated for user: {} (operation: {})", user.getLogin(), operationId);
        } else {
            result.put("success", false);
            result.put("message", "Failed to generate OTP code");
            logger.error("Failed to generate OTP code for user: {}", userId);
        }

        return result;
    }

    public Map<String, Object> validateOtpCode(int userId, String code) {
        Map<String, Object> result = new HashMap<>();

        Optional<OtpCode> otpCodeOpt = otpCodeDAO.findByCode(code);
        if (otpCodeOpt.isEmpty()) {
            result.put("success", false);
            result.put("message", "Invalid OTP code");
            logger.warn("Validation attempt with invalid code");
            return result;
        }

        OtpCode otpCode = otpCodeOpt.get();

        if (otpCode.getUserId() != userId) {
            result.put("success", false);
            result.put("message", "OTP code does not belong to this user");
            logger.warn("User {} attempted to validate code from user {}", userId, otpCode.getUserId());
            return result;
        }

        if (otpCode.getStatus() == OtpCode.Status.USED) {
            result.put("success", false);
            result.put("message", "OTP code already used");
            logger.warn("Attempt to reuse OTP code: {}", otpCode.getId());
            return result;
        }

        if (otpCode.getStatus() == OtpCode.Status.EXPIRED) {
            result.put("success", false);
            result.put("message", "OTP code expired");
            logger.warn("Validation attempt with expired code");
            return result;
        }

        if (LocalDateTime.now().isAfter(otpCode.getExpiresAt())) {
            otpCodeDAO.updateStatus(otpCode.getId(), OtpCode.Status.EXPIRED);
            result.put("success", false);
            result.put("message", "OTP code expired");
            logger.warn("OTP code marked as expired during validation");
            return result;
        }

        otpCodeDAO.updateStatus(otpCode.getId(), OtpCode.Status.USED);
        result.put("success", true);
        result.put("message", "OTP code validated successfully");
        result.put("operationId", otpCode.getOperationId());

        logger.info("OTP code validated successfully for operation: {}", otpCode.getOperationId());
        return result;
    }
}
