package com.airtribe.meditrack.service;

import com.airtribe.meditrack.contracts.Searchable;
import com.airtribe.meditrack.entity.Patient;
import com.airtribe.meditrack.exception.InvalidDataException;
import com.airtribe.meditrack.util.DataStore;
import com.airtribe.meditrack.util.IdGenerator;
import com.airtribe.meditrack.util.Validator;

import java.util.Comparator;
import java.util.List;

public final class PatientService implements Searchable<Patient> {
    private final DataStore<Patient> patients = new DataStore<>(Patient::getId);

    public Patient register(String name, String phone) {
        return register(name, phone, 0);
    }

    public Patient register(String name, String phone, int age) {
        Patient patient = new Patient(IdGenerator.getInstance().next("PAT"), name, phone, age);
        addPatient(patient);
        return patient;
    }

    public void addPatient(Patient patient) {
        patients.add(patient);
    }

    public void updatePatient(Patient patient) {
        patients.update(patient);
    }

    public void removePatient(String id) {
        patients.delete(id);
    }

    public Patient getPatient(String id) {
        try {
            return patients.get(id);
        } catch (InvalidDataException exception) {
            throw new InvalidDataException("Patient not found: " + id, exception);
        }
    }

    public List<Patient> getPatients() {
        return patients.values().stream().sorted(Comparator.comparing(Patient::getName)).toList();
    }

    @Override
    public List<Patient> search(String query) {
        return patients.values().stream()
                .filter(patient -> matches(query, patient.getId(), patient.getName(), patient.getPhone()))
                .sorted(Comparator.comparing(Patient::getName))
                .toList();
    }

    public Patient searchPatient(String idOrName) {
        String query = Validator.requireText(idOrName, "Patient search");
        Patient byId = patients.find(query);
        if (byId != null) {
            return byId;
        }
        return searchByName(query).stream().findFirst()
                .orElseThrow(() -> new InvalidDataException("No patient matches: " + query));
    }

    public List<Patient> searchPatient(String name, boolean exactMatch) {
        String query = Validator.requireText(name, "Patient name search").toLowerCase();
        return patients.values().stream()
                .filter(patient -> exactMatch
                        ? patient.getName().equalsIgnoreCase(query)
                        : patient.getName().toLowerCase().contains(query))
                .sorted(Comparator.comparing(Patient::getName))
                .toList();
    }

    public List<Patient> searchPatient(int age) {
        return searchByAge(age);
    }

    public List<Patient> searchByName(String name) {
        return searchPatient(name, false);
    }

    public List<Patient> searchByAge(int age) {
        if (age < 0 || age > 130) {
            throw new IllegalArgumentException("Age must be between 0 and 130.");
        }
        return patients.values().stream()
                .filter(patient -> patient.getAge() == age)
                .sorted(Comparator.comparing(Patient::getName))
                .toList();
    }
}
