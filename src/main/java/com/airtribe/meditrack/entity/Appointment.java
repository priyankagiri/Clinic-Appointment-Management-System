package com.airtribe.meditrack.entity;

import com.airtribe.meditrack.util.Validator;

import java.time.LocalDateTime;

public final class Appointment {
    public enum Status {
        BOOKED,
        CANCELLED
    }

    private final String id;
    private final Patient patient;
    private final Doctor doctor;
    private final LocalDateTime scheduledAt;
    private Status status = Status.BOOKED;

    public Appointment(String id, Patient patient, Doctor doctor, LocalDateTime scheduledAt) {
        this.id = id;
        this.patient = patient;
        this.doctor = doctor;
        this.scheduledAt = Validator.requireFuture(scheduledAt);
    }

    public String getId() {
        return id;
    }

    public Patient getPatient() {
        return patient;
    }

    public Doctor getDoctor() {
        return doctor;
    }

    public LocalDateTime getScheduledAt() {
        return scheduledAt;
    }

    public Status getStatus() {
        return status;
    }

    public void cancel() {
        if (status == Status.CANCELLED) {
            throw new IllegalStateException("Appointment is already cancelled.");
        }
        status = Status.CANCELLED;
    }
}
