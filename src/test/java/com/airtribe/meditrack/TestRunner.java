package com.airtribe.meditrack;

import com.airtribe.meditrack.entity.Appointment;
import com.airtribe.meditrack.entity.Bill;
import com.airtribe.meditrack.entity.Doctor;
import com.airtribe.meditrack.entity.Patient;
import com.airtribe.meditrack.exception.AppointmentNotFoundException;
import com.airtribe.meditrack.service.AppointmentService;

import java.time.LocalDateTime;

public final class TestRunner {
    private TestRunner() {
    }

    public static void main(String[] args) {
        AppointmentService service = new AppointmentService();
        Doctor doctor = new Doctor("DOC-1", "Dr. Test", "General Medicine", 500);
        Patient patient = new Patient("PAT-1", "Sam Patient", "555-0100");
        LocalDateTime slot = LocalDateTime.now().plusDays(1).withSecond(0).withNano(0);

        Appointment appointment = service.book(patient, doctor, slot);
        check(appointment.getStatus() == Appointment.Status.BOOKED, "new appointment is booked");
        check(new Bill("BILL-1", appointment).getAmount() == 500, "bill uses doctor's fee");
        expect(IllegalArgumentException.class, () -> service.book(patient, doctor, slot),
                "doctor cannot have overlapping appointments");

        service.cancel(appointment.getId());
        check(appointment.getStatus() == Appointment.Status.CANCELLED, "appointment can be cancelled");
        expect(IllegalArgumentException.class, () -> new Bill("BILL-2", appointment),
                "cancelled appointments cannot be billed");
        service.book(patient, doctor, slot);
        expect(AppointmentNotFoundException.class, () -> service.getAppointment("missing"),
                "unknown appointments are reported");
        System.out.println("All MediTrack manual tests passed.");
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
