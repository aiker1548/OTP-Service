package com.promo.dao;

import com.promo.config.DatabaseConfig;
import com.promo.model.OtpCode;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.sql.*;
import java.time.LocalDateTime;
import java.util.Optional;

public class OtpCodeDAO {
    private static final Logger logger = LogManager.getLogger(OtpCodeDAO.class);

    public int save(OtpCode otpCode) {
        String sql = "INSERT INTO otp_codes (user_id, operation_id, code, status, expires_at) " +
                    "VALUES (?, ?, ?, ?, ?) RETURNING id";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, otpCode.getUserId());
            stmt.setString(2, otpCode.getOperationId());
            stmt.setString(3, otpCode.getCode());
            stmt.setString(4, otpCode.getStatus().toString());
            stmt.setTimestamp(5, Timestamp.valueOf(otpCode.getExpiresAt()));
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    int id = rs.getInt("id");
                    logger.info("OTP code saved for user: {}", otpCode.getUserId());
                    return id;
                }
            }
        } catch (SQLException e) {
            logger.error("Error saving OTP code", e);
        }
        return -1;
    }

    public Optional<OtpCode> findById(int id) {
        String sql = "SELECT id, user_id, operation_id, code, status, created_at, expires_at " +
                    "FROM otp_codes WHERE id = ?";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, id);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapResultSetToOtpCode(rs));
                }
            }
        } catch (SQLException e) {
            logger.error("Error finding OTP code by id: {}", id, e);
        }
        return Optional.empty();
    }

    public Optional<OtpCode> findByCode(String code) {
        String sql = "SELECT id, user_id, operation_id, code, status, created_at, expires_at " +
                    "FROM otp_codes WHERE code = ? AND status = 'ACTIVE'";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, code);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapResultSetToOtpCode(rs));
                }
            }
        } catch (SQLException e) {
            logger.error("Error finding OTP code by code: {}", code, e);
        }
        return Optional.empty();
    }

    public boolean updateStatus(int id, OtpCode.Status newStatus) {
        String sql = "UPDATE otp_codes SET status = ? WHERE id = ?";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, newStatus.toString());
            stmt.setInt(2, id);
            int rowsAffected = stmt.executeUpdate();
            logger.info("OTP code status updated to: {}", newStatus);
            return rowsAffected > 0;
        } catch (SQLException e) {
            logger.error("Error updating OTP code status", e);
        }
        return false;
    }

    public int expireOldCodes() {
        String sql = "UPDATE otp_codes SET status = 'EXPIRED' WHERE status = 'ACTIVE' AND expires_at < NOW()";
        try (Connection conn = DatabaseConfig.getConnection();
             Statement stmt = conn.createStatement()) {
            int rowsAffected = stmt.executeUpdate(sql);
            logger.info("Expired {} old OTP codes", rowsAffected);
            return rowsAffected;
        } catch (SQLException e) {
            logger.error("Error expiring old OTP codes", e);
        }
        return 0;
    }

    public void deleteByUserId(int userId) {
        String sql = "DELETE FROM otp_codes WHERE user_id = ?";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, userId);
            stmt.executeUpdate();
            logger.info("Deleted OTP codes for user: {}", userId);
        } catch (SQLException e) {
            logger.error("Error deleting OTP codes for user", e);
        }
    }

    private OtpCode mapResultSetToOtpCode(ResultSet rs) throws SQLException {
        return new OtpCode(
                rs.getInt("id"),
                rs.getInt("user_id"),
                rs.getString("operation_id"),
                rs.getString("code"),
                OtpCode.Status.valueOf(rs.getString("status")),
                rs.getTimestamp("created_at").toLocalDateTime(),
                rs.getTimestamp("expires_at").toLocalDateTime()
        );
    }
}
