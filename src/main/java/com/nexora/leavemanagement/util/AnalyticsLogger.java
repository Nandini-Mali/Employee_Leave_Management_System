package com.nexora.leavemanagement.util;

import java.util.logging.Logger;

public final class AnalyticsLogger {

    private static final Logger LOGGER =
            Logger.getLogger(AnalyticsLogger.class.getName());

    private AnalyticsLogger() {
    }

    public static void log(String message) {

        if (message != null && !message.isBlank()) {
            LOGGER.info("ANALYTICS: " + message);
        }
    }

    public static void logLeaveApplied() {
        log("Leave application submitted.");
    }

    public static void logLeaveApproved(long leaveId) {
        log("Leave approved. ID: " + leaveId);
    }

    public static void logLeaveRejected(long leaveId) {
        log("Leave rejected. ID: " + leaveId);
    }
}