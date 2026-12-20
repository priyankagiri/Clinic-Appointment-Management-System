package com.airtribe.meditrack.entity;

import com.airtribe.meditrack.util.Validator;

public final class Doctor extends Person {
    private final String specialization;
    private final double consultationFee;

    public Doctor(String id, String name, String specialization, double consultationFee) {
        super(id, Validator.requireText(name, "Doctor name"), "N/A");
        this.specialization = Validator.requireText(specialization, "Specialization");
        this.consultationFee = Validator.requirePositive(consultationFee, "Consultation fee");
    }

    public String getSpecialization() {
        return specialization;
    }

    public double getConsultationFee() {
        return consultationFee;
    }
}
