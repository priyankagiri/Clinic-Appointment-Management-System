package com.airtribe.meditrack.util;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;

public final class DateUtil {
    private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    private DateUtil() {
    }

    public static LocalDateTime parseDateTime(String value) {
        try {
            return LocalDateTime.parse(Validator.requireText(value, "Appointment date/time"), FORMATTER);
        } catch (DateTimeParseException e) {
            throw new IllegalArgumentException("Use date and time format yyyy-MM-dd HH:mm.", e);
        }
    }

    public static String format(LocalDateTime value) {
        return value.format(FORMATTER);
    }
}
