package com.airtribe.meditrack.entity;

import com.airtribe.meditrack.contracts.Payable;
import com.airtribe.meditrack.constants.Constants;

import java.io.Serializable;

public class Bill implements Payable, Serializable {
    private static final long serialVersionUID = 1L;
    private final String id;
    private final Appointment appointment;

    public Bill(String id, Appointment appointment) {
        if (appointment.getStatus() == AppointmentStatus.CANCELLED) {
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

    protected Appointment getAppointment() {
        return appointment;
    }

    @Override
    public double getAmount() {
        return generateBill().amount();
    }

    public BillSummary generateBill() {
        return summaryFor(appointment.getDoctor().getConsultationFee());
    }

    public BillSummary summary() {
        return generateBill();
    }

    protected BillSummary summaryFor(double subtotal) {
        double roundedSubtotal = roundCurrency(subtotal);
        double tax = roundCurrency(roundedSubtotal * Constants.TAX_RATE);
        double amount = roundCurrency(roundedSubtotal + tax);
        return new BillSummary(id, getPatientName(), roundedSubtotal, tax, amount);
    }

    private static double roundCurrency(double amount) {
        long minorUnits = Math.round(amount * 100);
        return (double) minorUnits / 100;
    }
}
