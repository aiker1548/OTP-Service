package com.promo.config;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

public class DatabaseConfig {
    private static final Logger logger = LogManager.getLogger(DatabaseConfig.class);
    private static final Properties properties = loadProperties();

    private DatabaseConfig() {}

    public static String getUrl() {
        return properties.getProperty("db.url");
    }

    public static String getUser() {
        return properties.getProperty("db.user");
    }

    public static String getPassword() {
        return properties.getProperty("db.password");
    }

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(getUrl(), getUser(), getPassword());
    }

    public static void initializeDatabase() {
        try {
            Class.forName(properties.getProperty("db.driver"));
            Connection connection = getConnection();
            connection.close();
            logger.info("Database connection successful");
        } catch (ClassNotFoundException e) {
            logger.error("PostgreSQL driver not found", e);
            throw new RuntimeException(e);
        } catch (SQLException e) {
            logger.error("Failed to connect to database", e);
            throw new RuntimeException(e);
        }
    }

    private static Properties loadProperties() {
        Properties props = new Properties();
        try (InputStream input = DatabaseConfig.class.getClassLoader()
                .getResourceAsStream("application.properties")) {
            if (input == null) {
                logger.warn("application.properties not found");
                return props;
            }
            props.load(input);
        } catch (IOException e) {
            logger.error("Failed to load application.properties", e);
        }
        return props;
    }
}
