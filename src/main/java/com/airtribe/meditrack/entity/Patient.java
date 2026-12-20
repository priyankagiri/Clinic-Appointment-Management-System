package com.airtribe.meditrack.entity;

import com.airtribe.meditrack.util.Validator;

public final class Patient extends Person {
    public Patient(String id, String name, String phone) {
        super(id, Validator.requireText(name, "Patient name"), Validator.requireText(phone, "Phone"));
    }
}
