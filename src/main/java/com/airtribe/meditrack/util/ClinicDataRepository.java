package com.airtribe.meditrack.util;

import com.airtribe.meditrack.constants.Constants;
import com.airtribe.meditrack.entity.Appointment;
import com.airtribe.meditrack.entity.AppointmentStatus;
import com.airtribe.meditrack.entity.Doctor;
import com.airtribe.meditrack.entity.Patient;
import com.airtribe.meditrack.exception.InvalidDataException;
import com.airtribe.meditrack.service.AppointmentService;
import com.airtribe.meditrack.service.DoctorService;
import com.airtribe.meditrack.service.PatientService;

import java.io.IOException;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public final class ClinicDataRepository {
    public void load(DoctorService doctors, PatientService patients, AppointmentService appointments) throws IOException {
        loadDoctors(doctors);
        loadPatients(patients);
        loadAppointments(doctors, patients, appointments);
    }

    public void save(DoctorService doctors, PatientService patients, AppointmentService appointments) throws IOException {
        List<String[]> doctorRows = doctors.getDoctors().stream()
                .map(doctor -> new String[] {
                        doctor.getId(), doctor.getName(), doctor.getSpecialization(),
                        Double.toString(doctor.getConsultationFee())
                }).toList();
        List<String[]> patientRows = patients.getPatients().stream()
                .map(patient -> new String[] {
                        patient.getId(), patient.getName(), patient.getPhone(), Integer.toString(patient.getAge())
                }).toList();
        List<String[]> appointmentRows = appointments.getAppointments().stream()
                .map(appointment -> new String[] {
                        appointment.getId(), appointment.getPatient().getId(), appointment.getDoctor().getId(),
                        appointment.getScheduledAt().toString(), appointment.getStatus().name()
                }).toList();
        CSVUtil.writeRows(Constants.DOCTORS_CSV, doctorRows);
        CSVUtil.writeRows(Constants.PATIENTS_CSV, patientRows);
        CSVUtil.writeRows(Constants.APPOINTMENTS_CSV, appointmentRows);
    }

    private void loadDoctors(DoctorService doctors) throws IOException {
        int rowNumber = 0;
        for (String[] row : CSVUtil.readRows(Constants.DOCTORS_CSV)) {
            rowNumber++;
            requireColumnCount(row, 4, Constants.DOCTORS_CSV.toString(), rowNumber);
            try {
                Doctor doctor = new Doctor(row[0], row[1], row[2], Double.parseDouble(row[3]));
                doctors.addDoctor(doctor);
                IdGenerator.getInstance().observe(doctor.getId());
            } catch (RuntimeException exception) {
                throw invalidRow(Constants.DOCTORS_CSV.toString(), rowNumber, exception);
            }
        }
    }

    private void loadPatients(PatientService patients) throws IOException {
        int rowNumber = 0;
        for (String[] row : CSVUtil.readRows(Constants.PATIENTS_CSV)) {
            rowNumber++;
            requireColumnCount(row, 4, Constants.PATIENTS_CSV.toString(), rowNumber);
            try {
                Patient patient = new Patient(row[0], row[1], row[2], Integer.parseInt(row[3]));
                patients.addPatient(patient);
                IdGenerator.getInstance().observe(patient.getId());
            } catch (RuntimeException exception) {
                throw invalidRow(Constants.PATIENTS_CSV.toString(), rowNumber, exception);
            }
        }
    }

    private void loadAppointments(
            DoctorService doctors, PatientService patients, AppointmentService appointments) throws IOException {
        int rowNumber = 0;
        for (String[] row : CSVUtil.readRows(Constants.APPOINTMENTS_CSV)) {
            rowNumber++;
            requireColumnCount(row, 5, Constants.APPOINTMENTS_CSV.toString(), rowNumber);
            try {
                Appointment appointment = new Appointment(
                        row[0],
                        patients.getPatient(row[1]),
                        doctors.getDoctor(row[2]),
                        LocalDateTime.parse(row[3]),
                        AppointmentStatus.valueOf(row[4]));
                appointments.addAppointment(appointment);
                IdGenerator.getInstance().observe(appointment.getId());
            } catch (RuntimeException exception) {
                throw invalidRow(Constants.APPOINTMENTS_CSV.toString(), rowNumber, exception);
            }
        }
    }

    private static void requireColumnCount(String[] row, int expected, String file, int rowNumber) {
        if (row.length != expected) {
            throw invalidRow(file, rowNumber,
                    new IllegalArgumentException("Expected " + expected + " columns but found " + row.length));
        }
    }

    private static InvalidDataException invalidRow(String file, int rowNumber, RuntimeException cause) {
        return new InvalidDataException("Invalid data in " + file + " at row " + rowNumber + ".", cause);
    }
}
