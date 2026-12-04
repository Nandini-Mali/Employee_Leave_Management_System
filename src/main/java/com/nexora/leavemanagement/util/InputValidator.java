package com.nexora.leavemanagement.util;

public class InputValidator {

    public static String sanitize(String input) {

        if (input == null) {
            return "";
        }

        String value = input.trim()
                .replaceAll("(?i)<script\\b[^>]*>.*?</script\\s*>", "")
                .replaceAll("\\p{Cntrl}", "");

        return value;
    }

    public static boolean isValidName(String name) {

        return name != null
                && name.matches("[\\p{L} .'-]{2,100}");
    }

    public static boolean isNotEmpty(String value) {

        return value != null && !value.trim().isEmpty();
    }
}