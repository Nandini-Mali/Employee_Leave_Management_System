package com.nexora.leavemanagement.util;

import java.time.LocalDateTime;

public class AnalyticsLogger {

    public static void log(String message) {

        System.out.println(
                LocalDateTime.now() + " | ANALYTICS | " + message);
    }
}