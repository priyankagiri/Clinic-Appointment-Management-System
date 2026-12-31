package com.airtribe.meditrack.entity;

import com.airtribe.meditrack.util.Validator;

public final class Doctor extends Person implements Cloneable {
    private static final long serialVersionUID = 1L;

    private Specialization specialization;
    private double consultationFee;

    public Doctor(String id, String name, String specialization, double consultationFee) {
        super(id, Validator.requireText(name, "Doctor name"), "N/A");
        setSpecialization(Specialization.fromLabel(Validator.requireText(specialization, "Specialization")));
        setConsultationFee(consultationFee);
    }

    public Doctor(String id, String name, Specialization specialization, double consultationFee) {
        super(id, name, "N/A");
        setSpecialization(specialization);
        setConsultationFee(consultationFee);
    }

    public Doctor(Doctor source) {
        this(source.getId(), source.getName(), source.getSpecialization(), source.getConsultationFee());
        setPhone(source.getPhone());
    }

    public String getSpecialization() {
        return specialization.getLabel();
    }

    public Specialization getSpecializationType() {
        return specialization;
    }

    public void setSpecialization(Specialization specialization) {
        if (specialization == null) {
            throw new IllegalArgumentException("Specialization is required.");
        }
        this.specialization = specialization;
    }

    public double getConsultationFee() {
        return consultationFee;
    }

    public void setConsultationFee(double consultationFee) {
        this.consultationFee = Validator.requirePositive(consultationFee, "Consultation fee");
    }

    @Override
    public Doctor clone() {
        return new Doctor(this);
    }
}
