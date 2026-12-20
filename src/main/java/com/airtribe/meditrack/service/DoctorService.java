package com.airtribe.meditrack.service;

import com.airtribe.meditrack.contracts.Searchable;
import com.airtribe.meditrack.entity.Doctor;
import com.airtribe.meditrack.entity.Specialization;
import com.airtribe.meditrack.exception.InvalidDataException;
import com.airtribe.meditrack.util.DataStore;

import java.util.Comparator;
import java.util.List;

public final class DoctorService implements Searchable<Doctor> {
    private final DataStore<Doctor> doctors = new DataStore<>(Doctor::getId);

    public void addDoctor(Doctor doctor) {
        doctors.add(doctor);
    }

    public void updateDoctor(Doctor doctor) {
        doctors.update(doctor);
    }

    public void removeDoctor(String id) {
        doctors.delete(id);
    }

    public Doctor getDoctor(String id) {
        try {
            return doctors.get(id);
        } catch (InvalidDataException exception) {
            throw new InvalidDataException("Doctor not found: " + id, exception);
        }
    }

    public List<Doctor> getDoctors() {
        return doctors.values().stream().sorted(Comparator.comparing(Doctor::getName)).toList();
    }

    @Override
    public List<Doctor> search(String query) {
        return doctors.values().stream()
                .filter(doctor -> matches(query, doctor.getName(), doctor.getSpecialization(), doctor.getId()))
                .sorted(Comparator.comparing(Doctor::getName))
                .toList();
    }

    public List<Doctor> searchBySpecialization(Specialization specialization) {
        return doctors.values().stream()
                .filter(doctor -> doctor.getSpecializationType() == specialization)
                .sorted(Comparator.comparing(Doctor::getName))
                .toList();
    }

    public double averageConsultationFee() {
        return doctors.values().stream().mapToDouble(Doctor::getConsultationFee).average().orElse(0);
    }
}
