package com.masroofy.util;

import java.time.LocalDate;

public class ValidationUtils {

    public static boolean isPositiveDouble(double value) {
        return value > 0;
    }

    public static boolean isValidDateRange(LocalDate start, LocalDate end) {
        if (start == null || end == null) return false;
        return end.isAfter(start);
    }

    public static boolean isNumeric(String text) {
        if (text == null || text.isBlank()) return false;
        try {
            Double.parseDouble(text);
            return true;
        } catch (NumberFormatException e) {
            return false;
        }
    }
}