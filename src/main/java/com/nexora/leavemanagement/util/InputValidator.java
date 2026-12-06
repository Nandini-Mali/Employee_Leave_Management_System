package com.nexora.leavemanagement.util;

public final class InputValidator {

    private InputValidator() {
    }

    public static String sanitize(String input) {
        return input == null ? "" : input.trim();
    }

    public static boolean isValidName(String name) {

        return name != null
                && name.matches("[\\p{L} .'-]{2,100}");
    }

    public static boolean isNotEmpty(String value) {
        return value != null && !value.isBlank();
    }
}
