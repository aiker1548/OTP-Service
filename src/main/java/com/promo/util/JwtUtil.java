package com.promo.util;

import com.promo.config.ServerConfig;
import com.promo.model.User;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.util.Date;
import java.util.Optional;

public class JwtUtil {
    private static final Logger logger = LogManager.getLogger(JwtUtil.class);
    private static final ServerConfig config = new ServerConfig();
    private static final byte[] key = config.getJwtSecret().getBytes();

    public static String generateToken(User user) {
        long now = System.currentTimeMillis();
        Date expiryDate = new Date(now + config.getJwtExpiration());

        String token = Jwts.builder()
                .setSubject(String.valueOf(user.getId()))
                .claim("login", user.getLogin())
                .claim("role", user.getRole().toString())
                .setIssuedAt(new Date(now))
                .setExpiration(expiryDate)
                .signWith(SignatureAlgorithm.HS256, key)
                .compact();

        logger.debug("JWT token generated for user: {}", user.getLogin());
        return token;
    }

    public static Optional<Integer> getUserIdFromToken(String token) {
        try {
            Claims claims = Jwts.parser()
                    .setSigningKey(key)
                    .parseClaimsJws(token)
                    .getBody();
            String userId = claims.getSubject();
            logger.debug("Token parsed successfully, userId: {}", userId);
            return Optional.of(Integer.parseInt(userId));
        } catch (Exception e) {
            logger.warn("Invalid token", e);
            return Optional.empty();
        }
    }

    public static Optional<String> getRoleFromToken(String token) {
        try {
            Claims claims = Jwts.parser()
                    .setSigningKey(key)
                    .parseClaimsJws(token)
                    .getBody();
            String role = (String) claims.get("role");
            return Optional.of(role);
        } catch (Exception e) {
            logger.warn("Failed to extract role from token", e);
            return Optional.empty();
        }
    }

    public static boolean validateToken(String token) {
        try {
            Jwts.parser()
                    .setSigningKey(key)
                    .parseClaimsJws(token);
            return true;
        } catch (Exception e) {
            logger.warn("Token validation failed", e);
            return false;
        }
    }
}
