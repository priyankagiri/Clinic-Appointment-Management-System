package com.airtribe.meditrack.util;

import java.util.concurrent.atomic.AtomicInteger;

public final class IdGenerator {
    private static final IdGenerator INSTANCE = new IdGenerator();
    private static final AtomicInteger SEQUENCE;

    static {
        SEQUENCE = new AtomicInteger();
    }

    private IdGenerator() {
    }

    public static IdGenerator getInstance() {
        return INSTANCE;
    }

    public String next(String prefix) {
        return prefix + "-" + SEQUENCE.incrementAndGet();
    }

    public void observe(String id) {
        int separator = id.lastIndexOf('-');
        if (separator < 0) {
            return;
        }
        try {
            int existing = Integer.parseInt(id.substring(separator + 1));
            SEQUENCE.accumulateAndGet(existing, Math::max);
        } catch (NumberFormatException exception) {
            throw new IllegalArgumentException("ID must end with a numeric sequence: " + id, exception);
        }
    }
}
