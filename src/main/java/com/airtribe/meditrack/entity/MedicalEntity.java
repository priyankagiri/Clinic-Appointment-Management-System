package com.airtribe.meditrack.entity;

import com.airtribe.meditrack.util.Validator;

import java.util.Objects;
import java.io.Serializable;

public abstract class MedicalEntity implements Serializable {
    private static final long serialVersionUID = 1L;
    private final String id;

    protected MedicalEntity(String id) {
        this.id = Validator.requireText(id, "ID");
    }

    public final String getId() {
        return id;
    }

    public abstract String getDisplayName();

    @Override
    public final boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (other == null || getClass() != other.getClass()) {
            return false;
        }
        MedicalEntity that = (MedicalEntity) other;
        return id.equals(that.id);
    }

    @Override
    public final int hashCode() {
        return Objects.hash(getClass(), id);
    }
}
