package com.promo.dao;

import com.promo.config.DatabaseConfig;
import com.promo.model.OtpConfig;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.sql.*;
import java.util.Optional;

public class OtpConfigDAO {
    private static final Logger logger = LogManager.getLogger(OtpConfigDAO.class);

    public Optional<OtpConfig> getConfig() {
        String sql = "SELECT id, code_length, ttl_seconds, updated_at FROM otp_config LIMIT 1";
        try (Connection conn = DatabaseConfig.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            if (rs.next()) {
                OtpConfig config = new OtpConfig(
                        rs.getInt("id"),
                        rs.getInt("code_length"),
                        rs.getInt("ttl_seconds"),
                        rs.getTimestamp("updated_at").toLocalDateTime()
                );
                logger.debug("OTP config retrieved: length={}, ttl={}", config.getCodeLength(), config.getTtlSeconds());
                return Optional.of(config);
            }
        } catch (SQLException e) {
            logger.error("Error retrieving OTP config", e);
        }
        return Optional.empty();
    }

    public boolean updateConfig(int codeLength, int ttlSeconds) {
        String sql = "UPDATE otp_config SET code_length = ?, ttl_seconds = ?, updated_at = NOW() " +
                    "WHERE id = (SELECT id FROM otp_config LIMIT 1)";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, codeLength);
            stmt.setInt(2, ttlSeconds);
            int rowsAffected = stmt.executeUpdate();
            logger.info("OTP config updated: length={}, ttl={}", codeLength, ttlSeconds);
            return rowsAffected > 0;
        } catch (SQLException e) {
            logger.error("Error updating OTP config", e);
        }
        return false;
    }
}
