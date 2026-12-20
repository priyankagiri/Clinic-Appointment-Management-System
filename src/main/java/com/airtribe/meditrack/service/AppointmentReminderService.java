package com.airtribe.meditrack.service;

import com.airtribe.meditrack.entity.Appointment;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.Timer;
import java.util.TimerTask;

public final class AppointmentReminderService implements AutoCloseable {
    private final Timer timer = new Timer("meditrack-appointment-reminders", true);

    public void schedule(Appointment appointment) {
        schedule(appointment, () -> System.out.printf(
                "Reminder: appointment %s with %s is starting now.%n",
                appointment.getId(), appointment.getDoctor().getName()));
    }

    public void schedule(Appointment appointment, Runnable action) {
        long delay = Math.max(0, Duration.between(LocalDateTime.now(), appointment.getScheduledAt()).toMillis());
        timer.schedule(new TimerTask() {
            @Override
            public void run() {
                if (appointment.getStatus() != com.airtribe.meditrack.entity.AppointmentStatus.CANCELLED) {
                    action.run();
                }
            }
        }, delay);
    }

    @Override
    public void close() {
        timer.cancel();
    }
}
