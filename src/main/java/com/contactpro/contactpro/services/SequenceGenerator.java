package com.contactpro.contactpro.services;

import java.util.concurrent.atomic.AtomicInteger;

public class SequenceGenerator {

    private static final SequenceGenerator instance;

    private final AtomicInteger counter = new AtomicInteger(0);

    private SequenceGenerator(){}

    // Static block runs once at class load; wraps construction in try/catch
    static {
        try {
            instance = new SequenceGenerator();
        } catch (Exception e) {
            // Convert any checked exception into RuntimeException so class loading fails fast
            throw new RuntimeException("Exception occurred in creating singleton instance");
        }
    }

    public static SequenceGenerator getInstance() {
        return instance;
    }

    /** Returns the next id in the sequence (1, 2, 3, ...). Thread-safe. */
    public int nextId() {
        return counter.incrementAndGet();
    }
}
