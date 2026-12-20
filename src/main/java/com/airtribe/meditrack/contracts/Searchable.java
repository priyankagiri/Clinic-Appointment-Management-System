package com.airtribe.meditrack.contracts;

import java.util.List;

public interface Searchable<T> {
    List<T> search(String query);

    default boolean matches(String query, String... values) {
        String normalized = query == null ? "" : query.trim().toLowerCase();
        for (String value : values) {
            if (value != null && value.toLowerCase().contains(normalized)) {
                return true;
            }
        }
        return false;
    }
}
