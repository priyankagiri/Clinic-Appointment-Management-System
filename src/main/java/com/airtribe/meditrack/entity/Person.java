package com.airtribe.meditrack.entity;

import com.airtribe.meditrack.util.Validator;

public abstract class Person extends MedicalEntity {
    private static final long serialVersionUID = 1L;

    private String name;
    private String phone;

    protected Person(String id, String name, String phone) {
        super(id);
        setName(name);
        setPhone(phone);
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = Validator.requireText(name, "Name");
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = Validator.requireText(phone, "Phone");
    }

    @Override
    public String getDisplayName() {
        return name;
    }
}
