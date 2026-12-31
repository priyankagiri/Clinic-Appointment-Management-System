package com.airtribe.meditrack.entity;

import java.util.Arrays;

public enum Specialization {
    CARDIOLOGY("Cardiology"),
    DERMATOLOGY("Dermatology"),
    GENERAL_MEDICINE("General Medicine"),
    PEDIATRICS("Pediatrics"),
    NEUROLOGY("Neurology");

    private final String label;

    Specialization(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }

    public static Specialization fromLabel(String value) {
        return Arrays.stream(values())
                .filter(specialization -> specialization.label.equalsIgnoreCase(value.trim()))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Unknown specialization: " + value));
    }

    @Override
    public String toString() {
        return label;
    }
}
