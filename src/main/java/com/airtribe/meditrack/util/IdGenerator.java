package com.airtribe.meditrack.util;

import java.util.concurrent.atomic.AtomicLong;

public final class IdGenerator {
    private static final AtomicLong SEQUENCE = new AtomicLong();

    private IdGenerator() {
    }

    public static String next(String prefix) {
        return prefix + "-" + SEQUENCE.incrementAndGet();
    }
}
