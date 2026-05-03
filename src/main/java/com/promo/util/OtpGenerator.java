package com.promo.util;

import java.io.FileWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Random;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class OtpGenerator {
    private static final Logger logger = LogManager.getLogger(OtpGenerator.class);
    private static final Random random = new Random();
    private static final String OTP_FILE = "otp_codes.txt";

    public static String generateCode(int length) {
        StringBuilder code = new StringBuilder();
        for (int i = 0; i < length; i++) {
            code.append(random.nextInt(10));
        }
        logger.debug("Generated OTP code of length: {}", length);
        return code.toString();
    }

    public static void saveCodeToFile(String code, String login, String operationId) {
        try {
            // Создаем директорию если её нет
            Files.createDirectories(Paths.get("."));
            
            // Добавляем код в файл
            String timestamp = LocalDateTime.now().format(DateTimeFormatter.ISO_DATE_TIME);
            String content = String.format("[%s] User: %s | Operation: %s | Code: %s%n",
                    timestamp, login, operationId, code);

            try (FileWriter fw = new FileWriter(OTP_FILE, true)) {
                fw.append(content);
            }

            logger.info("OTP code saved to file for user: {}", login);
        } catch (IOException e) {
            logger.error("Error saving OTP code to file", e);
        }
    }
}
