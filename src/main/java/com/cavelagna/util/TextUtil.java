package com.cavelagna.util;

public final class TextUtil {
    private TextUtil() {
    }

    public static String trimToNull(String value) {
        if (value == null) {
            return null;
        }
        String trimmed = value.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }

    public static String normalizeEmail(String email) {
        if (email == null) {
            return null;
        }
        return email.trim().toLowerCase();
    }

    public static boolean hasOutSpaces(String value) {
        return value != null && !value.trim().equals(value);
    }

}
