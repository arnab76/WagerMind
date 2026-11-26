package com.wagermind.util;

import java.sql.Timestamp;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;

public final class DateUtil {

    private static final DateTimeFormatter DATE_FORMAT =
            DateTimeFormatter.ofPattern("dd-MM-yyyy");

    private static final DateTimeFormatter DATE_TIME_FORMAT =
            DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm:ss");

    private static final DateTimeFormatter DISPLAY_DATE_FORMAT =
            DateTimeFormatter.ofPattern("dd MMM yyyy");

    private DateUtil() {
        // Prevent object creation.
    }

    /**
     * Returns the current date.
     */
    public static LocalDate getCurrentDate() {
        return LocalDate.now();
    }

    /**
     * Returns the current date and time.
     */
    public static LocalDateTime getCurrentDateTime() {
        return LocalDateTime.now();
    }

    /**
     * Formats a LocalDate as dd-MM-yyyy.
     */
    public static String formatDate(LocalDate date) {

        if (date == null) {
            return "";
        }

        return date.format(DATE_FORMAT);
    }

    /**
     * Formats a LocalDateTime as dd-MM-yyyy HH:mm:ss.
     */
    public static String formatDateTime(LocalDateTime dateTime) {

        if (dateTime == null) {
            return "";
        }

        return dateTime.format(DATE_TIME_FORMAT);
    }

    /**
     * Formats a SQL Timestamp for display.
     */
    public static String formatTimestamp(Timestamp timestamp) {

        if (timestamp == null) {
            return "";
        }

        return formatDateTime(timestamp.toLocalDateTime());
    }

    /**
     * Formats a date as dd MMM yyyy.
     *
     * Example: 10 Nov 2026
     */
    public static String formatDisplayDate(LocalDate date) {

        if (date == null) {
            return "";
        }

        return date.format(DISPLAY_DATE_FORMAT);
    }

    /**
     * Parses a date in dd-MM-yyyy format.
     */
    public static LocalDate parseDate(String date) {

        if (date == null || date.trim().isEmpty()) {
            return null;
        }

        try {
            return LocalDate.parse(
                    date.trim(),
                    DATE_FORMAT
            );

        } catch (DateTimeParseException e) {
            return null;
        }
    }

    /**
     * Converts LocalDateTime into SQL Timestamp.
     */
    public static Timestamp toTimestamp(LocalDateTime dateTime) {

        if (dateTime == null) {
            return null;
        }

        return Timestamp.valueOf(dateTime);
    }

    /**
     * Converts SQL Timestamp into LocalDateTime.
     */
    public static LocalDateTime toLocalDateTime(Timestamp timestamp) {

        if (timestamp == null) {
            return null;
        }

        return timestamp.toLocalDateTime();
    }

    /**
     * Calculates the number of seconds between two times.
     */
    public static long getDurationInSeconds(
            LocalDateTime start,
            LocalDateTime end) {

        if (start == null || end == null || end.isBefore(start)) {
            return 0;
        }

        return java.time.Duration.between(start, end).getSeconds();
    }
}