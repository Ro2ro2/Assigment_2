package com.masroofy.util;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;

public class DateUtils {

    private static final DateTimeFormatter FMT =
        DateTimeFormatter.ofPattern("yyyy-MM-dd");

    public static long daysBetween(LocalDate start, LocalDate end) {
        return ChronoUnit.DAYS.between(start, end);
    }

    // How many days remain from today until the cycle end (inclusive of today)
    public static int remainingDays(LocalDate endDate) {
        long days = ChronoUnit.DAYS.between(LocalDate.now(), endDate) + 1;
        return (int) Math.max(days, 1); // never divide by zero
    }

    public static boolean isNewDay(LocalDate lastLogin) {
        return !lastLogin.equals(LocalDate.now());
    }

    public static boolean isLastDay(LocalDate endDate) {
        return LocalDate.now().equals(endDate);
    }

    public static String format(LocalDate date) {
        return date.format(FMT);
    }

    public static LocalDate parse(String dateStr) {
        return LocalDate.parse(dateStr, FMT);
    }
}