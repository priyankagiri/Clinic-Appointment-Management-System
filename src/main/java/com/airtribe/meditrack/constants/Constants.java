package com.airtribe.meditrack.constants;

import java.nio.file.Path;

public final class Constants {
    public static final double TAX_RATE;
    public static final Path DATA_DIRECTORY;
    public static final Path DOCTORS_CSV;
    public static final Path PATIENTS_CSV;
    public static final Path APPOINTMENTS_CSV;

    static {
        TAX_RATE = 0.05;
        DATA_DIRECTORY = Path.of(System.getProperty("meditrack.data.dir", "data"));
        DOCTORS_CSV = DATA_DIRECTORY.resolve("doctors.csv");
        PATIENTS_CSV = DATA_DIRECTORY.resolve("patients.csv");
        APPOINTMENTS_CSV = DATA_DIRECTORY.resolve("appointments.csv");
    }

    private Constants() {
    }
}
