package com.airtribe.meditrack.util;

import java.time.LocalDateTime;

public final class Validator {
    private Validator() {
    }

    public static String requireText(String value, String field) {
        if (value == null || value.isBlank() || value.indexOf('\n') >= 0 || value.indexOf('\r') >= 0) {
            throw new IllegalArgumentException(field + " is required.");
        }
        return value.trim();
    }

    public static double requirePositive(double value, String field) {
        if (!Double.isFinite(value) || value <= 0) {
            throw new IllegalArgumentException(field + " must be greater than zero.");
        }
        return value;
    }

    public static LocalDateTime requireFuture(LocalDateTime value) {
        if (value == null || !value.isAfter(LocalDateTime.now())) {
            throw new IllegalArgumentException("Appointment time must be in the future.");
        }
        return value;
    }
}
