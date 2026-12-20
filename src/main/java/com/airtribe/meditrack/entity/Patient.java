package com.airtribe.meditrack.entity;

import com.airtribe.meditrack.util.Validator;

public final class Patient extends Person implements Cloneable {
    private static final long serialVersionUID = 1L;

    private int age;

    public Patient(String id, String name, String phone) {
        this(id, name, phone, 0);
    }

    public Patient(String id, String name, String phone, int age) {
        super(id, Validator.requireText(name, "Patient name"), Validator.requireText(phone, "Phone"));
        setAge(age);
    }

    public Patient(Patient source) {
        this(source.getId(), source.getName(), source.getPhone(), source.getAge());
    }

    public int getAge() {
        return age;
    }

    public void setAge(int age) {
        if (age < 0 || age > 130) {
            throw new IllegalArgumentException("Age must be between 0 and 130.");
        }
        this.age = age;
    }

    @Override
    public Patient clone() {
        return new Patient(this);
    }
}
