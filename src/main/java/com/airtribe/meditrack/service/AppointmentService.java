package com.airtribe.meditrack.service;

import com.airtribe.meditrack.entity.Appointment;
import com.airtribe.meditrack.entity.AppointmentStatus;
import com.airtribe.meditrack.entity.Doctor;
import com.airtribe.meditrack.entity.Patient;
import com.airtribe.meditrack.exception.AppointmentNotFoundException;
import com.airtribe.meditrack.util.DataStore;
import com.airtribe.meditrack.util.IdGenerator;
import com.airtribe.meditrack.util.Validator;

import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public final class AppointmentService {
    private final DataStore<Appointment> appointments = new DataStore<>(Appointment::getId);

    public synchronized Appointment book(Patient patient, Doctor doctor, LocalDateTime scheduledAt) {
        Validator.requireFuture(scheduledAt);
        boolean slotTaken = appointments.values().stream().anyMatch(existing ->
                existing.getStatus() != AppointmentStatus.CANCELLED
                        && existing.getDoctor().getId().equals(doctor.getId())
                        && existing.getScheduledAt().equals(scheduledAt));
        if (slotTaken) {
            throw new IllegalArgumentException("Doctor already has an appointment at that time.");
        }
        Appointment appointment = new Appointment(
                IdGenerator.getInstance().next("APT"), patient, doctor, scheduledAt);
        appointments.add(appointment);
        return appointment;
    }

    public synchronized void addAppointment(Appointment appointment) {
        boolean slotTaken = appointments.values().stream().anyMatch(existing ->
                existing.getStatus() != AppointmentStatus.CANCELLED
                        && appointment.getStatus() != AppointmentStatus.CANCELLED
                        && existing.getDoctor().getId().equals(appointment.getDoctor().getId())
                        && existing.getScheduledAt().equals(appointment.getScheduledAt()));
        if (slotTaken) {
            throw new IllegalArgumentException("Loaded data contains a duplicate doctor time slot.");
        }
        appointments.add(appointment);
    }

    public Appointment getAppointment(String id) {
        Appointment appointment = appointments.find(id);
        if (appointment == null) {
            throw new AppointmentNotFoundException(id);
        }
        return appointment;
    }

    public synchronized void confirm(String id) {
        getAppointment(id).confirm();
    }

    public synchronized void cancel(String id) {
        getAppointment(id).cancel();
    }

    public List<Appointment> getAppointments() {
        return appointments.values().stream()
                .sorted(Comparator.comparing(Appointment::getScheduledAt))
                .toList();
    }

    public boolean hasActiveAppointmentForPatient(String patientId) {
        return appointments.values().stream().anyMatch(appointment ->
                appointment.getStatus() != AppointmentStatus.CANCELLED
                        && appointment.getPatient().getId().equals(patientId));
    }

    public boolean hasActiveAppointmentForDoctor(String doctorId) {
        return appointments.values().stream().anyMatch(appointment ->
                appointment.getStatus() != AppointmentStatus.CANCELLED
                        && appointment.getDoctor().getId().equals(doctorId));
    }

    public boolean hasAppointmentForPatient(String patientId) {
        return appointments.values().stream()
                .anyMatch(appointment -> appointment.getPatient().getId().equals(patientId));
    }

    public boolean hasAppointmentForDoctor(String doctorId) {
        return appointments.values().stream()
                .anyMatch(appointment -> appointment.getDoctor().getId().equals(doctorId));
    }

    public synchronized void removeHistoryForPatient(String patientId) {
        removeCancelledHistory(appointments.values().stream()
                .filter(appointment -> appointment.getPatient().getId().equals(patientId))
                .toList());
    }

    public synchronized void removeHistoryForDoctor(String doctorId) {
        removeCancelledHistory(appointments.values().stream()
                .filter(appointment -> appointment.getDoctor().getId().equals(doctorId))
                .toList());
    }

    public Map<String, Long> appointmentsPerDoctor() {
        return appointments.values().stream()
                .filter(appointment -> appointment.getStatus() != AppointmentStatus.CANCELLED)
                .collect(Collectors.groupingBy(
                        appointment -> appointment.getDoctor().getName(), Collectors.counting()));
    }

    private void removeCancelledHistory(List<Appointment> history) {
        if (history.stream().anyMatch(appointment -> appointment.getStatus() != AppointmentStatus.CANCELLED)) {
            throw new IllegalStateException("Cancel active appointments before deleting related records.");
        }
        history.forEach(appointment -> appointments.delete(appointment.getId()));
    }
}
