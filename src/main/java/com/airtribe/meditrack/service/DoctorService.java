package com.airtribe.meditrack.service;

import com.airtribe.meditrack.contracts.Searchable;
import com.airtribe.meditrack.entity.Doctor;
import com.airtribe.meditrack.exception.InvalidDataException;

import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public final class DoctorService implements Searchable<Doctor> {
    private final Map<String, Doctor> doctors = new ConcurrentHashMap<>();

    public void addDoctor(Doctor doctor) {
        if (doctors.putIfAbsent(doctor.getId(), doctor) != null) {
            throw new InvalidDataException("Doctor ID already exists: " + doctor.getId());
        }
    }

    public Doctor getDoctor(String id) {
        Doctor doctor = doctors.get(id);
        if (doctor == null) {
            throw new InvalidDataException("Doctor not found: " + id);
        }
        return doctor;
    }

    public Collection<Doctor> getDoctors() {
        return List.copyOf(doctors.values());
    }

    @Override
    public List<Doctor> search(String query) {
        String term = query.toLowerCase();
        return doctors.values().stream()
                .filter(doctor -> doctor.getName().toLowerCase().contains(term)
                        || doctor.getSpecialization().toLowerCase().contains(term))
                .toList();
    }
}
