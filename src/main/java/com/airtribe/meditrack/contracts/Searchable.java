package com.airtribe.meditrack.contracts;

import java.util.List;

public interface Searchable<T> {
    List<T> search(String query);
}
