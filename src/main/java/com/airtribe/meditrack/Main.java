package com.airtribe.meditrack;

import com.airtribe.meditrack.entity.Appointment;
import com.airtribe.meditrack.entity.Bill;
import com.airtribe.meditrack.entity.Doctor;
import com.airtribe.meditrack.entity.Patient;
import com.airtribe.meditrack.exception.InvalidDataException;
import com.airtribe.meditrack.service.AppointmentService;
import com.airtribe.meditrack.service.DoctorService;
import com.airtribe.meditrack.service.PatientService;
import com.airtribe.meditrack.util.DateUtil;
import com.airtribe.meditrack.util.IdGenerator;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Scanner;

public final class Main {
    private final Scanner input = new Scanner(System.in);
    private final DoctorService doctors = new DoctorService();
    private final PatientService patients = new PatientService();
    private final AppointmentService appointments = new AppointmentService();

    private Main() {
        doctors.addDoctor(new Doctor(IdGenerator.next("DOC"), "Dr. Maya Rao", "Cardiology", 750));
        doctors.addDoctor(new Doctor(IdGenerator.next("DOC"), "Dr. Arun Das", "General Medicine", 500));
    }

    public static void main(String[] args) {
        new Main().run();
    }

    private void run() {
        System.out.println("MediTrack Clinic & Appointment Management");
        boolean running = true;
        while (running) {
            printMenu();
            String choice = input.nextLine().trim();
            try {
                switch (choice) {
                    case "1" -> listDoctors();
                    case "2" -> registerPatient();
                    case "3" -> bookAppointment();
                    case "4" -> listAppointments();
                    case "5" -> cancelAppointment();
                    case "6" -> createBill();
                    case "0" -> running = false;
                    default -> System.out.println("Choose a listed option.");
                }
            } catch (InvalidDataException | IllegalArgumentException e) {
                System.out.println("Unable to complete request: " + e.getMessage());
            }
        }
        System.out.println("Goodbye.");
    }

    private void printMenu() {
        System.out.println("""
                \n1. List doctors
                2. Register patient
                3. Book appointment
                4. List appointments
                5. Cancel appointment
                6. Generate bill
                0. Exit
                """);
        System.out.print("Select: ");
    }

    private void listDoctors() {
        doctors.getDoctors().forEach(doctor ->
                System.out.printf("%s | %s | %s | Fee: %.2f%n",
                        doctor.getId(), doctor.getName(), doctor.getSpecialization(), doctor.getConsultationFee()));
    }

    private void registerPatient() {
        System.out.print("Patient name: ");
        String name = input.nextLine();
        System.out.print("Phone: ");
        String phone = input.nextLine();
        Patient patient = patients.register(name, phone);
        System.out.println("Registered patient ID: " + patient.getId());
    }

    private void bookAppointment() {
        listDoctors();
        System.out.print("Patient ID: ");
        String patientId = input.nextLine().trim();
        System.out.print("Doctor ID: ");
        String doctorId = input.nextLine().trim();
        System.out.print("Date and time (yyyy-MM-dd HH:mm): ");
        LocalDateTime time = DateUtil.parseDateTime(input.nextLine().trim());
        Appointment appointment = appointments.book(
                patients.getPatient(patientId), doctors.getDoctor(doctorId), time);
        System.out.println("Booked appointment ID: " + appointment.getId());
    }

    private void listAppointments() {
        List<Appointment> all = appointments.getAppointments();
        if (all.isEmpty()) {
            System.out.println("No appointments found.");
            return;
        }
        all.forEach(appointment -> System.out.printf("%s | %s | %s | %s | %s%n",
                appointment.getId(), appointment.getPatient().getName(), appointment.getDoctor().getName(),
                DateUtil.format(appointment.getScheduledAt()), appointment.getStatus()));
    }

    private void cancelAppointment() {
        System.out.print("Appointment ID: ");
        appointments.cancel(input.nextLine().trim());
        System.out.println("Appointment cancelled.");
    }

    private void createBill() {
        System.out.print("Appointment ID: ");
        Appointment appointment = appointments.getAppointment(input.nextLine().trim());
        Bill bill = new Bill(IdGenerator.next("BILL"), appointment);
        System.out.printf("Bill %s | Patient: %s | Amount: %.2f%n",
                bill.getId(), bill.getPatientName(), bill.getAmount());
    }
}
