package com.promo;

import com.sun.net.httpserver.HttpServer;
import com.promo.config.DatabaseConfig;
import com.promo.config.ServerConfig;
import com.promo.handler.AuthHandler;
import com.promo.handler.AdminHandler;
import com.promo.handler.UserHandler;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.io.IOException;
import java.net.InetSocketAddress;

public class OtpServiceApplication {
    private static final Logger logger = LogManager.getLogger(OtpServiceApplication.class);

    public static void main(String[] args) {
        try {
            logger.info("Starting OTP Service Application...");

            // Try to initialize database (non-blocking)
            try {
                DatabaseConfig.initializeDatabase();
                logger.info("Database initialized successfully");
            } catch (Exception dbError) {
                logger.warn("Database not available at startup, will retry on first request: {}", dbError.getMessage());
            }

            // Start expired OTP cleanup scheduler
            OtpCleanupScheduler.startScheduler();
            logger.info("OTP cleanup scheduler started");

            // Create HTTP server
            ServerConfig config = new ServerConfig();
            HttpServer server = HttpServer.create(
                    new InetSocketAddress("0.0.0.0", config.getPort()),
                    0
            );

            // Register handlers
            server.createContext("/auth", new AuthHandler());
            server.createContext("/admin", new AdminHandler());
            server.createContext("/user", new UserHandler());

            server.setExecutor(null);
            server.start();

            logger.info("OTP Service started on port {}", config.getPort());
            System.out.println("✓ Server running on http://localhost:" + config.getPort());
            System.out.println("✓ Press Ctrl+C to stop");

        } catch (Exception e) {
            logger.error("Failed to start server", e);
            System.exit(1);
        }
    }
}
