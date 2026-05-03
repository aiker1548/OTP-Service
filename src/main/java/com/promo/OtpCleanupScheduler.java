package com.promo;

import com.promo.dao.OtpCodeDAO;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.util.Timer;
import java.util.TimerTask;

public class OtpCleanupScheduler {
    private static final Logger logger = LogManager.getLogger(OtpCleanupScheduler.class);
    private static final Timer timer = new Timer("OTP-Cleanup-Scheduler", true);
    private static final long CLEANUP_INTERVAL = 60000; // 1 minute

    private OtpCleanupScheduler() {}

    public static void startScheduler() {
        timer.scheduleAtFixedRate(new TimerTask() {
            @Override
            public void run() {
                try {
                    OtpCodeDAO otpCodeDAO = new OtpCodeDAO();
                    int expiredCount = otpCodeDAO.expireOldCodes();
                    if (expiredCount > 0) {
                        logger.info("Expired {} OTP codes", expiredCount);
                    }
                } catch (Exception e) {
                    logger.error("Error in OTP cleanup scheduler", e);
                }
            }
        }, CLEANUP_INTERVAL, CLEANUP_INTERVAL);

        logger.info("OTP Cleanup Scheduler started with interval: {} ms", CLEANUP_INTERVAL);
    }

    public static void stopScheduler() {
        timer.cancel();
        logger.info("OTP Cleanup Scheduler stopped");
    }
}
