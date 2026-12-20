package com.airtribe.meditrack.entity;

import com.airtribe.meditrack.contracts.Payable;

public final class Bill implements Payable {
    private final String id;
    private final Appointment appointment;

    public Bill(String id, Appointment appointment) {
        if (appointment.getStatus() != Appointment.Status.BOOKED) {
            throw new IllegalArgumentException("Cannot bill a cancelled appointment.");
        }
        this.id = id;
        this.appointment = appointment;
    }

    public String getId() {
        return id;
    }

    public String getPatientName() {
        return appointment.getPatient().getName();
    }

    @Override
    public double getAmount() {
        return appointment.getDoctor().getConsultationFee();
    }

    public BillSummary summary() {
        return new BillSummary(id, getPatientName(), getAmount());
    }
}
