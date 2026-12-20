package com.airtribe.meditrack.entity;

public final class FollowUpBill extends Bill {
    private static final long serialVersionUID = 1L;

    public FollowUpBill(String id, Appointment appointment) {
        super(id, appointment);
    }

    @Override
    public BillSummary generateBill() {
        double discountedSubtotal = getAppointment().getDoctor().getConsultationFee() * 0.5;
        return summaryFor(discountedSubtotal);
    }
}
