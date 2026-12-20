package com.airtribe.meditrack.service;

import com.airtribe.meditrack.entity.Patient;
import com.airtribe.meditrack.exception.InvalidDataException;
import com.airtribe.meditrack.util.IdGenerator;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public final class PatientService {
    private final Map<String, Patient> patients = new ConcurrentHashMap<>();

    public Patient register(String name, String phone) {
        Patient patient = new Patient(IdGenerator.next("PAT"), name, phone);
        patients.put(patient.getId(), patient);
        return patient;
    }

    public Patient getPatient(String id) {
        Patient patient = patients.get(id);
        if (patient == null) {
            throw new InvalidDataException("Patient not found: " + id);
        }
        return patient;
    }
}
