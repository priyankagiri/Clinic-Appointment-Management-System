package com.airtribe.meditrack.service;

import com.airtribe.meditrack.entity.Appointment;
import com.airtribe.meditrack.entity.Doctor;
import com.airtribe.meditrack.entity.Patient;
import com.airtribe.meditrack.exception.AppointmentNotFoundException;
import com.airtribe.meditrack.util.IdGenerator;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public final class AppointmentService {
    private final Map<String, Appointment> appointments = new ConcurrentHashMap<>();

    public synchronized Appointment book(Patient patient, Doctor doctor, LocalDateTime scheduledAt) {
        boolean slotTaken = appointments.values().stream().anyMatch(existing ->
                existing.getStatus() == Appointment.Status.BOOKED
                        && existing.getDoctor().getId().equals(doctor.getId())
                        && existing.getScheduledAt().equals(scheduledAt));
        if (slotTaken) {
            throw new IllegalArgumentException("Doctor already has an appointment at that time.");
        }
        Appointment appointment = new Appointment(IdGenerator.next("APT"), patient, doctor, scheduledAt);
        appointments.put(appointment.getId(), appointment);
        return appointment;
    }

    public Appointment getAppointment(String id) {
        Appointment appointment = appointments.get(id);
        if (appointment == null) {
            throw new AppointmentNotFoundException(id);
        }
        return appointment;
    }

    public synchronized void cancel(String id) {
        getAppointment(id).cancel();
    }

    public List<Appointment> getAppointments() {
        return appointments.values().stream()
                .sorted((first, second) -> first.getScheduledAt().compareTo(second.getScheduledAt()))
                .toList();
    }
}
