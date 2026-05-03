package com.promo.config;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

public class ServerConfig {
    private static final Properties properties = loadProperties();

    public int getPort() {
        String port = properties.getProperty("server.port", "8080");
        return Integer.parseInt(port);
    }

    public String getJwtSecret() {
        return properties.getProperty("jwt.secret", "default-secret-key-change-me");
    }

    public long getJwtExpiration() {
        String expiration = properties.getProperty("jwt.expiration", "3600000");
        return Long.parseLong(expiration);
    }

    private static Properties loadProperties() {
        Properties props = new Properties();
        try (InputStream input = ServerConfig.class.getClassLoader()
                .getResourceAsStream("application.properties")) {
            if (input != null) {
                props.load(input);
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
        return props;
    }
}
