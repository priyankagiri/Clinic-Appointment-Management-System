package com.airtribe.meditrack.util;

import com.airtribe.meditrack.exception.InvalidDataException;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.function.Function;

public final class DataStore<T> implements Iterable<T> {
    private final Map<String, T> items = new HashMap<>();
    private final Function<T, String> idExtractor;

    public DataStore(Function<T, String> idExtractor) {
        this.idExtractor = Objects.requireNonNull(idExtractor, "ID extractor is required.");
    }

    public synchronized void add(T item) {
        String id = Objects.requireNonNull(idExtractor.apply(Objects.requireNonNull(item, "Item is required.")),
                "Item ID is required.");
        if (items.putIfAbsent(id, item) != null) {
            throw new InvalidDataException("Record ID already exists: " + id);
        }
    }

    public synchronized T get(String id) {
        T item = items.get(id);
        if (item == null) {
            throw new InvalidDataException("Record not found: " + id);
        }
        return item;
    }

    public synchronized T find(String id) {
        return items.get(id);
    }

    public synchronized void update(T item) {
        String id = Objects.requireNonNull(idExtractor.apply(Objects.requireNonNull(item, "Item is required.")),
                "Item ID is required.");
        if (!items.containsKey(id)) {
            throw new InvalidDataException("Record not found: " + id);
        }
        items.put(id, item);
    }

    public synchronized T delete(String id) {
        T removed = items.remove(id);
        if (removed == null) {
            throw new InvalidDataException("Record not found: " + id);
        }
        return removed;
    }

    public synchronized List<T> values() {
        return new ArrayList<>(items.values());
    }

    public synchronized int size() {
        return items.size();
    }

    @Override
    public synchronized Iterator<T> iterator() {
        return values().iterator();
    }
}
