package com.airtribe.meditrack;

import com.airtribe.meditrack.constants.Constants;
import com.airtribe.meditrack.entity.Appointment;
import com.airtribe.meditrack.entity.Bill;
import com.airtribe.meditrack.entity.Doctor;
import com.airtribe.meditrack.entity.FollowUpBill;
import com.airtribe.meditrack.entity.Patient;
import com.airtribe.meditrack.entity.Specialization;
import com.airtribe.meditrack.exception.InvalidDataException;
import com.airtribe.meditrack.service.AppointmentService;
import com.airtribe.meditrack.service.AppointmentReminderService;
import com.airtribe.meditrack.service.DoctorService;
import com.airtribe.meditrack.service.PatientService;
import com.airtribe.meditrack.util.ClinicDataRepository;
import com.airtribe.meditrack.util.DateUtil;
import com.airtribe.meditrack.util.IdGenerator;

import java.io.IOException;
import java.text.NumberFormat;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Scanner;

public final class Main implements AutoCloseable {
    private final Scanner input = new Scanner(System.in);
    private final DoctorService doctors = new DoctorService();
    private final PatientService patients = new PatientService();
    private final AppointmentService appointments = new AppointmentService();
    private final AppointmentReminderService reminders = new AppointmentReminderService();
    private final ClinicDataRepository repository = new ClinicDataRepository();
    private final NumberFormat currency = NumberFormat.getCurrencyInstance(Locale.forLanguageTag("en-IN"));

    private Main(boolean loadData) throws IOException {
        if (loadData) {
            repository.load(doctors, patients, appointments);
            System.out.println("Loaded clinic data from " + Constants.DATA_DIRECTORY.toAbsolutePath());
            appointments.getAppointments().stream()
                    .filter(appointment -> appointment.getScheduledAt().isAfter(LocalDateTime.now()))
                    .forEach(reminders::schedule);
        }
        if (doctors.getDoctors().isEmpty()) {
            doctors.addDoctor(new Doctor(
                    IdGenerator.getInstance().next("DOC"), "Dr. Maya Rao", "Cardiology", 750));
            doctors.addDoctor(new Doctor(
                    IdGenerator.getInstance().next("DOC"), "Dr. Arun Das", "General Medicine", 500));
        }
    }

    public static void main(String[] args) throws IOException {
        if (Arrays.stream(args).anyMatch(argument -> !"--loadData".equals(argument))) {
            throw new IllegalArgumentException("Supported argument: --loadData");
        }
        boolean loadData = Arrays.asList(args).contains("--loadData");
        try (Main application = new Main(loadData)) {
            application.run();
        }
    }

    private void run() throws IOException {
        System.out.println("MediTrack Clinic & Appointment Management");
        boolean running = true;
        while (running) {
            printMenu();
            String choice = input.nextLine().trim();
            try {
                switch (choice) {
                    case "1" -> listDoctors();
                    case "2" -> addDoctor();
                    case "3" -> updateDoctor();
                    case "4" -> removeDoctor();
                    case "5" -> listPatients();
                    case "6" -> registerPatient();
                    case "7" -> updatePatient();
                    case "8" -> removePatient();
                    case "9" -> searchPatients();
                    case "10" -> bookAppointment();
                    case "11" -> listAppointments();
                    case "12" -> confirmAppointment();
                    case "13" -> cancelAppointment();
                    case "14" -> createBill();
                    case "15" -> showAnalytics();
                    case "16" -> saveData();
                    case "0" -> running = false;
                    default -> System.out.println("Choose a listed option.");
                }
            } catch (InvalidDataException | IllegalArgumentException | IllegalStateException exception) {
                System.out.println("Unable to complete request: " + exception.getMessage());
            }
        }
        saveData();
        System.out.println("Clinic data saved. Goodbye.");
    }

    private void printMenu() {
        System.out.println("""
                \n1. List doctors
                2. Add doctor
                3. Update doctor
                4. Remove doctor
                5. List patients
                6. Register patient
                7. Update patient
                8. Remove patient
                9. Search patients
                10. Book appointment
                11. List appointments
                12. Confirm appointment
                13. Cancel appointment
                14. Generate bill
                15. Clinic analytics
                16. Save data
                0. Save and exit
                """);
        System.out.print("Select: ");
    }

    private void listDoctors() {
        List<Doctor> all = doctors.getDoctors();
        if (all.isEmpty()) {
            System.out.println("No doctors found.");
            return;
        }
        all.forEach(doctor -> System.out.printf("%s | %s | %s | Fee: %s%n",
                doctor.getId(), doctor.getName(), doctor.getSpecialization(),
                currency.format(doctor.getConsultationFee())));
    }

    private void addDoctor() {
        System.out.print("Doctor name: ");
        String name = input.nextLine();
        System.out.println("Specializations: " + Arrays.toString(Specialization.values()));
        System.out.print("Specialization: ");
        Specialization specialization = Specialization.fromLabel(input.nextLine());
        System.out.print("Consultation fee (INR): ");
        double fee = Double.parseDouble(input.nextLine().trim());
        Doctor doctor = new Doctor(IdGenerator.getInstance().next("DOC"), name, specialization, fee);
        doctors.addDoctor(doctor);
        System.out.println("Added doctor: " + doctor.getId());
    }

    private void updateDoctor() {
        System.out.print("Doctor ID: ");
        Doctor doctor = doctors.getDoctor(input.nextLine().trim());
        System.out.print("New name [" + doctor.getName() + "]: ");
        String name = input.nextLine();
        if (!name.isBlank()) {
            doctor.setName(name);
        }
        System.out.println("Specializations: " + Arrays.toString(Specialization.values()));
        System.out.print("New specialization [" + doctor.getSpecialization() + "]: ");
        String specialization = input.nextLine();
        if (!specialization.isBlank()) {
            doctor.setSpecialization(Specialization.fromLabel(specialization));
        }
        System.out.print("New consultation fee [" + currency.format(doctor.getConsultationFee()) + "]: ");
        String fee = input.nextLine().trim();
        if (!fee.isBlank()) {
            doctor.setConsultationFee(Double.parseDouble(fee));
        }
        doctors.updateDoctor(doctor);
        System.out.println("Doctor updated.");
    }

    private void removeDoctor() {
        System.out.print("Doctor ID: ");
        String id = input.nextLine().trim();
        appointments.removeHistoryForDoctor(id);
        doctors.removeDoctor(id);
        System.out.println("Doctor and cancelled appointment history removed.");
    }

    private void listPatients() {
        List<Patient> all = patients.getPatients();
        if (all.isEmpty()) {
            System.out.println("No patients found.");
            return;
        }
        all.forEach(patient -> System.out.printf("%s | %s | Age: %s | Phone: %s%n",
                patient.getId(), patient.getName(), patient.getAge() == 0 ? "not provided" : patient.getAge(),
                patient.getPhone()));
    }

    private void registerPatient() {
        System.out.print("Patient name: ");
        String name = input.nextLine();
        System.out.print("Phone: ");
        String phone = input.nextLine();
        System.out.print("Age (optional, 0 if not provided): ");
        String ageInput = input.nextLine().trim();
        int age = ageInput.isEmpty() ? 0 : Integer.parseInt(ageInput);
        Patient patient = patients.register(name, phone, age);
        System.out.println("Registered patient ID: " + patient.getId());
    }

    private void updatePatient() {
        System.out.print("Patient ID: ");
        Patient patient = patients.getPatient(input.nextLine().trim());
        System.out.print("New name [" + patient.getName() + "]: ");
        String name = input.nextLine();
        if (!name.isBlank()) {
            patient.setName(name);
        }
        System.out.print("New phone [" + patient.getPhone() + "]: ");
        String phone = input.nextLine();
        if (!phone.isBlank()) {
            patient.setPhone(phone);
        }
        System.out.print("New age [" + patient.getAge() + "]: ");
        String age = input.nextLine().trim();
        if (!age.isBlank()) {
            patient.setAge(Integer.parseInt(age));
        }
        patients.updatePatient(patient);
        System.out.println("Patient updated.");
    }

    private void removePatient() {
        System.out.print("Patient ID: ");
        String id = input.nextLine().trim();
        appointments.removeHistoryForPatient(id);
        patients.removePatient(id);
        System.out.println("Patient and cancelled appointment history removed.");
    }

    private void searchPatients() {
        System.out.print("Search by [1] ID/name or [2] age: ");
        String mode = input.nextLine().trim();
        List<Patient> matches = switch (mode) {
            case "1" -> {
                System.out.print("Patient ID or name: ");
                String query = input.nextLine().trim();
                Patient exactId = patients.getPatients().stream()
                        .filter(patient -> patient.getId().equalsIgnoreCase(query))
                        .findFirst().orElse(null);
                yield exactId == null ? patients.searchPatient(query, false) : List.of(exactId);
            }
            case "2" -> {
                System.out.print("Age: ");
                yield patients.searchPatient(Integer.parseInt(input.nextLine().trim()));
            }
            default -> throw new IllegalArgumentException("Choose search option 1 or 2.");
        };
        if (matches.isEmpty()) {
            System.out.println("No matching patients found.");
        } else {
            matches.forEach(patient -> System.out.printf("%s | %s | Age: %d | Phone: %s%n",
                    patient.getId(), patient.getName(), patient.getAge(), patient.getPhone()));
        }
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
        reminders.schedule(appointment);
        System.out.println("Booked appointment ID: " + appointment.getId() + " (PENDING)");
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

    private void confirmAppointment() {
        System.out.print("Appointment ID: ");
        appointments.confirm(input.nextLine().trim());
        System.out.println("Appointment confirmed.");
    }

    private void cancelAppointment() {
        System.out.print("Appointment ID: ");
        appointments.cancel(input.nextLine().trim());
        System.out.println("Appointment cancelled.");
    }

    private void createBill() {
        System.out.print("Appointment ID: ");
        Appointment appointment = appointments.getAppointment(input.nextLine().trim());
        System.out.print("Bill type [1] Standard [2] Follow-up: ");
        String type = input.nextLine().trim();
        Bill bill = switch (type) {
            case "1" -> new Bill(IdGenerator.getInstance().next("BILL"), appointment);
            case "2" -> new FollowUpBill(IdGenerator.getInstance().next("BILL"), appointment);
            default -> throw new IllegalArgumentException("Choose bill type 1 or 2.");
        };
        var summary = bill.generateBill();
        System.out.printf("Bill %s | Patient: %s | Subtotal: %s | Tax: %s | Total: %s%n",
                summary.billId(), summary.patientName(), currency.format(summary.subtotal()),
                currency.format(summary.tax()), currency.format(summary.amount()));
    }

    private void showAnalytics() {
        System.out.printf("Average doctor fee: %s%n", currency.format(doctors.averageConsultationFee()));
        Map<String, Long> counts = appointments.appointmentsPerDoctor();
        if (counts.isEmpty()) {
            System.out.println("No active appointments for analytics.");
            return;
        }
        System.out.println("Active appointments per doctor:");
        counts.forEach((doctor, count) -> System.out.printf("%s: %d%n", doctor, count));
    }

    private void saveData() throws IOException {
        repository.save(doctors, patients, appointments);
        System.out.println("Saved clinic data to " + Constants.DATA_DIRECTORY.toAbsolutePath());
    }

    @Override
    public void close() throws IOException {
        reminders.close();
        input.close();
    }
}
