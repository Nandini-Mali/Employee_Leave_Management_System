package com.nexora.leavemanagement.util;

import java.time.LocalDateTime;

public final class AnalyticsLogger {

    private AnalyticsLogger() {
    }

    public static void log(String message) {

        System.out.println(
                LocalDateTime.now()
                + " | ANALYTICS | "
                + message);
    }

    public static void logLeaveApplied(String employeeName) {

        log("Leave applied by: " + employeeName);
    }

    public static void logLeaveApproved(long leaveId) {

        log("Leave approved. ID: " + leaveId);
    }

    public static void logLeaveRejected(long leaveId) {

        log("Leave rejected. ID: " + leaveId);
    }
}
