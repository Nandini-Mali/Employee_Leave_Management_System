package com.nexora.leavemanagement.util;

public final class InputValidator {

    private InputValidator() {
    }

    public static String sanitize(String input) {

        if (input == null) {
            return "";
        }

        String value = input.trim();

        // Remove script blocks and their contents.
        value = value.replaceAll(
                "(?is)<script\\b[^>]*>.*?</script\\s*>", "");

        // Remove remaining HTML tags.
        value = value.replaceAll(
                "(?is)<[^>]*>", "");

        // Remove control characters.
        value = value.replaceAll(
                "[\\p{Cntrl}&&[^\r\n\t]]", "");

        return value.trim();
    }

    public static boolean isValidName(String name) {

        String value = sanitize(name);

        return value.matches("[\\p{L} .'-]{2,100}");
    }

    public static boolean isNotEmpty(String value) {

        return value != null && !sanitize(value).isEmpty();
    }

    public static boolean isValidLength(
            String value, int maxLength) {

        return value != null
                && sanitize(value).length() <= maxLength;
    }

    public static boolean isValidReason(String reason) {

        String value = sanitize(reason);

        return !value.isBlank() && value.length() <= 500;
    }
}