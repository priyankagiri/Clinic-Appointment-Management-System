package com.airtribe.meditrack;

import com.airtribe.meditrack.entity.Appointment;
import com.airtribe.meditrack.entity.AppointmentStatus;
import com.airtribe.meditrack.entity.Bill;
import com.airtribe.meditrack.entity.BillSummary;
import com.airtribe.meditrack.entity.Doctor;
import com.airtribe.meditrack.entity.FollowUpBill;
import com.airtribe.meditrack.entity.Patient;
import com.airtribe.meditrack.entity.Specialization;
import com.airtribe.meditrack.exception.AppointmentNotFoundException;
import com.airtribe.meditrack.exception.InvalidDataException;
import com.airtribe.meditrack.service.AppointmentService;
import com.airtribe.meditrack.service.AppointmentReminderService;
import com.airtribe.meditrack.service.DoctorService;
import com.airtribe.meditrack.service.PatientService;
import com.airtribe.meditrack.util.ClinicDataRepository;
import com.airtribe.meditrack.util.CSVUtil;
import com.airtribe.meditrack.util.SerializationUtil;

import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.Future;

public final class TestRunner {
    private TestRunner() {
    }

    public static void main(String[] args) throws Exception {
        Path dataDirectory = Files.createTempDirectory("meditrack-data-");
        System.setProperty("meditrack.data.dir", dataDirectory.toString());
        try {
            testRepositoryRoundTrip();
            testPatientsAndDoctors();
            testAppointmentsBillingAndCloning();
            testCsvRoundTrip();
            testSerializationRoundTrip();
            testConcurrencyAndReminder();
            System.out.println("All MediTrack manual tests passed.");
        } finally {
            Files.deleteIfExists(dataDirectory.resolve("doctors.csv"));
            Files.deleteIfExists(dataDirectory.resolve("patients.csv"));
            Files.deleteIfExists(dataDirectory.resolve("appointments.csv"));
            Files.deleteIfExists(dataDirectory);
            System.clearProperty("meditrack.data.dir");
        }
    }

    private static void testRepositoryRoundTrip() throws Exception {
        DoctorService doctors = new DoctorService();
        PatientService patients = new PatientService();
        AppointmentService appointments = new AppointmentService();
        doctors.addDoctor(new Doctor("DOC-81", "Dr. Data", Specialization.NEUROLOGY, 900));
        patients.addPatient(new Patient("PAT-82", "Asha, Rao", "555-0182", 28));
        Appointment appointment = appointments.book(
                patients.getPatient("PAT-82"), doctors.getDoctor("DOC-81"),
                LocalDateTime.now().plusDays(3).withSecond(0).withNano(0));
        appointments.confirm(appointment.getId());

        ClinicDataRepository repository = new ClinicDataRepository();
        repository.save(doctors, patients, appointments);

        DoctorService restoredDoctors = new DoctorService();
        PatientService restoredPatients = new PatientService();
        AppointmentService restoredAppointments = new AppointmentService();
        repository.load(restoredDoctors, restoredPatients, restoredAppointments);
        check(restoredDoctors.getDoctor("DOC-81").getSpecializationType() == Specialization.NEUROLOGY,
                "CSV repository reloads doctors");
        check(restoredPatients.getPatient("PAT-82").getName().equals("Asha, Rao"),
                "CSV repository preserves quoted patient values");
        check(restoredAppointments.getAppointment(appointment.getId()).getStatus() == AppointmentStatus.CONFIRMED,
                "CSV repository reloads appointment status and references");
    }

    private static void testPatientsAndDoctors() {
        PatientService patients = new PatientService();
        Patient patient = patients.register("Asha Rao", "555-0100", 34);
        check(patients.searchPatient(patient.getId()).equals(patient), "patient search by ID");
        check(patients.searchPatient("Asha", false).contains(patient), "patient search by name");
        check(patients.searchPatient(34).contains(patient), "patient search by age");

        Patient changed = patients.searchPatient(patient.getId());
        changed.setName("Asha Kumar");
        patients.updatePatient(changed);
        check(patients.search("Kumar").contains(patient), "patient update and general search");
        check(patients.searchPatient("Asha Kumar").equals(patient), "overloaded patient search by name");
        patients.removePatient(patient.getId());
        expect(InvalidDataException.class, () -> patients.getPatient(patient.getId()), "patient deletion");

        DoctorService doctors = new DoctorService();
        Doctor doctor = new Doctor("DOC-1", "Dr. Test", Specialization.GENERAL_MEDICINE, 500);
        doctors.addDoctor(doctor);
        check(doctors.search("general").contains(doctor), "doctor specialization search");
        check(doctors.searchBySpecialization(Specialization.GENERAL_MEDICINE).contains(doctor),
                "doctor enum specialization filter");
        check(doctors.averageConsultationFee() == 500, "average consultation fee");
        doctor.setConsultationFee(600);
        doctors.updateDoctor(doctor);
        check(doctors.getDoctor(doctor.getId()).getConsultationFee() == 600, "doctor update");
        doctors.removeDoctor(doctor.getId());
        expect(InvalidDataException.class, () -> doctors.getDoctor(doctor.getId()),
                "doctor deletion reports a missing doctor");
        try {
            doctors.getDoctor("missing");
            throw new AssertionError("Expected missing doctor error.");
        } catch (InvalidDataException exception) {
            check(exception.getCause() != null, "domain exception preserves its cause");
        }
        expect(IllegalArgumentException.class, () -> Specialization.fromLabel("unknown"),
                "invalid specialization is rejected");
    }

    private static void testAppointmentsBillingAndCloning() {
        AppointmentService service = new AppointmentService();
        Doctor doctor = new Doctor("DOC-2", "Dr. Test", Specialization.GENERAL_MEDICINE, 500);
        Patient patient = new Patient("PAT-2", "Sam Patient", "555-0101", 42);
        LocalDateTime slot = LocalDateTime.now().plusDays(1).withSecond(0).withNano(0);

        Appointment appointment = service.book(patient, doctor, slot);
        check(appointment.getStatus() == AppointmentStatus.PENDING, "new appointment is pending");
        check(new Bill("BILL-1", appointment).getAmount() == 525, "standard bill includes tax");
        Bill polymorphicBill = new FollowUpBill("BILL-2", appointment);
        check(polymorphicBill.generateBill().amount() == 262.5, "follow-up bill overrides calculation");
        expect(IllegalArgumentException.class, () -> service.book(patient, doctor, slot),
                "doctor cannot have overlapping active appointments");

        appointment.confirm();
        check(appointment.getStatus() == AppointmentStatus.CONFIRMED, "pending appointment can be confirmed");
        Appointment copiedAppointment = appointment.clone();
        check(copiedAppointment != appointment, "appointment clone has a distinct instance");
        check(copiedAppointment.getPatient() != patient && copiedAppointment.getDoctor() != doctor,
                "appointment clone deep-copies nested people");
        copiedAppointment.getPatient().setName("Changed copy");
        check(!patient.getName().equals(copiedAppointment.getPatient().getName()),
                "mutating nested clone does not change original");

        Patient copiedPatient = patient.clone();
        copiedPatient.setPhone("555-9999");
        check(!patient.getPhone().equals(copiedPatient.getPhone()), "patient clone is independent");
        check(patient.equals(patient.clone()) && patient.hashCode() == patient.clone().hashCode(),
                "entity equality and hash code use stable identity");
        check(appointment.equals(appointment.clone()), "appointment equality uses its ID");
        BillSummary summary = new Bill("BILL-3", appointment).generateBill();
        check(summary.subtotal() == 500 && summary.tax() == 25 && summary.amount() == 525,
                "immutable bill summary contains subtotal, tax and total");

        service.cancel(appointment.getId());
        check(appointment.getStatus() == AppointmentStatus.CANCELLED, "appointment can be cancelled");
        expect(IllegalArgumentException.class, () -> new Bill("BILL-4", appointment),
                "cancelled appointments cannot be billed");
        Appointment rebooked = service.book(patient, doctor, slot);
        expect(AppointmentNotFoundException.class, () -> service.getAppointment("missing"),
                "unknown appointments are reported");
        expect(IllegalStateException.class, () -> service.removeHistoryForPatient(patient.getId()),
                "active appointment references cannot be deleted");
        service.cancel(rebooked.getId());
        service.removeHistoryForPatient(patient.getId());
        check(service.getAppointments().isEmpty(), "cancelled appointment history can be removed with its patient");
    }

    private static void testCsvRoundTrip() throws Exception {
        Path directory = Files.createTempDirectory("meditrack-test-");
        Path file = directory.resolve("quoted.csv");
        String[] expected = {"PAT-1", "Rao, \"Asha\"", "555-0100"};
        try {
            CSVUtil.writeRows(file, Collections.singletonList(expected));
            List<String[]> rows = CSVUtil.readRows(file);
            check(rows.size() == 1 && Arrays.equals(rows.get(0), expected),
                    "CSV round-trip preserves delimiters and quotes");
        } finally {
            Files.deleteIfExists(file);
            Files.deleteIfExists(directory);
        }
    }

    private static void testSerializationRoundTrip() throws Exception {
        Path directory = Files.createTempDirectory("meditrack-serialization-");
        Path file = directory.resolve("appointment.bin");
        Appointment appointment = new Appointment(
                "APT-SERIAL", new Patient("PAT-SERIAL", "Asha", "555-0123"),
                new Doctor("DOC-SERIAL", "Dr. Rao", Specialization.CARDIOLOGY, 750),
                LocalDateTime.now().plusDays(2));
        try {
            SerializationUtil.write(file, appointment);
            Appointment restored = SerializationUtil.read(file, Appointment.class);
            check(appointment.equals(restored)
                            && restored.getPatient().getName().equals("Asha")
                            && restored.getScheduledAt().equals(appointment.getScheduledAt()),
                    "Java serialization round-trip");
        } finally {
            Files.deleteIfExists(file);
            Files.deleteIfExists(directory);
        }
    }

    private static void testConcurrencyAndReminder() throws Exception {
        AppointmentService service = new AppointmentService();
        Doctor doctor = new Doctor("DOC-THREAD", "Dr. Thread", Specialization.CARDIOLOGY, 800);
        Patient patient = new Patient("PAT-THREAD", "Rita Thread", "555-0155");
        LocalDateTime slot = LocalDateTime.now().plusDays(1).withSecond(0).withNano(0);
        CountDownLatch ready = new CountDownLatch(2);
        CountDownLatch start = new CountDownLatch(1);
        ExecutorService workers = Executors.newFixedThreadPool(2);
        try {
            Future<Boolean> first = workers.submit(() -> tryBook(service, patient, doctor, slot, ready, start));
            Future<Boolean> second = workers.submit(() -> tryBook(service, patient, doctor, slot, ready, start));
            check(ready.await(2, TimeUnit.SECONDS), "booking workers become ready");
            start.countDown();
            check(first.get() ^ second.get(), "synchronized booking accepts only one simultaneous request");
        } finally {
            start.countDown();
            workers.shutdownNow();
        }

        CountDownLatch reminderFired = new CountDownLatch(1);
        Appointment soon = new Appointment(
                "APT-REMINDER", patient, doctor, LocalDateTime.now().plusNanos(100_000_000));
        try (AppointmentReminderService reminders = new AppointmentReminderService()) {
            reminders.schedule(soon, reminderFired::countDown);
            check(reminderFired.await(2, TimeUnit.SECONDS), "TimerTask fires the appointment reminder");
        }
    }

    private static boolean tryBook(
            AppointmentService service, Patient patient, Doctor doctor, LocalDateTime slot,
            CountDownLatch ready, CountDownLatch start) throws InterruptedException {
        ready.countDown();
        start.await();
        try {
            service.book(patient, doctor, slot);
            return true;
        } catch (IllegalArgumentException duplicate) {
            return false;
        }
    }

    private static void check(boolean condition, String description) {
        if (!condition) {
            throw new AssertionError("Failed: " + description);
        }
    }

    private static void expect(Class<? extends RuntimeException> type, Runnable action, String description) {
        try {
            action.run();
        } catch (RuntimeException exception) {
            if (type.isInstance(exception)) {
                return;
            }
            throw new AssertionError("Failed: " + description, exception);
        }
        throw new AssertionError("Failed: " + description + " (no exception thrown)");
    }
}
