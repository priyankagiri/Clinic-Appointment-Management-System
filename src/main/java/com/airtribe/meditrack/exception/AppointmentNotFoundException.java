package com.airtribe.meditrack.exception;

public class AppointmentNotFoundException extends RuntimeException {
    private static final long serialVersionUID = 1L;

    public AppointmentNotFoundException(String id) {
        super("Appointment not found: " + id);
    }
}
