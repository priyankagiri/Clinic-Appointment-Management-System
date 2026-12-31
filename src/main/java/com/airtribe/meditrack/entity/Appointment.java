package com.airtribe.meditrack.entity;

import com.airtribe.meditrack.util.Validator;

import java.time.LocalDateTime;
import java.io.Serializable;

public final class Appointment implements Cloneable, Serializable {
    private static final long serialVersionUID = 1L;
    private final String id;
    private final Patient patient;
    private final Doctor doctor;
    private final LocalDateTime scheduledAt;
    private volatile AppointmentStatus status;

    public Appointment(String id, Patient patient, Doctor doctor, LocalDateTime scheduledAt) {
        this(id, patient, doctor, scheduledAt, AppointmentStatus.PENDING);
    }

    public Appointment(String id, Patient patient, Doctor doctor, LocalDateTime scheduledAt, AppointmentStatus status) {
        this.id = Validator.requireText(id, "Appointment ID");
        this.patient = java.util.Objects.requireNonNull(patient, "Patient is required.");
        this.doctor = java.util.Objects.requireNonNull(doctor, "Doctor is required.");
        this.scheduledAt = java.util.Objects.requireNonNull(scheduledAt, "Appointment time is required.");
        this.status = java.util.Objects.requireNonNull(status, "Appointment status is required.");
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

    public AppointmentStatus getStatus() {
        return status;
    }

    public void confirm() {
        if (status != AppointmentStatus.PENDING) {
            throw new IllegalStateException("Only pending appointments can be confirmed.");
        }
        status = AppointmentStatus.CONFIRMED;
    }

    public void cancel() {
        if (status == AppointmentStatus.CANCELLED) {
            throw new IllegalStateException("Appointment is already cancelled.");
        }
        status = AppointmentStatus.CANCELLED;
    }

    @Override
    public Appointment clone() {
        return new Appointment(id, patient.clone(), doctor.clone(), scheduledAt, status);
    }

    @Override
    public boolean equals(Object other) {
        return this == other || other instanceof Appointment that && id.equals(that.id);
    }

    @Override
    public int hashCode() {
        return id.hashCode();
    }
}
