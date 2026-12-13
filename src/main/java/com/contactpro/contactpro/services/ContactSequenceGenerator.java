package com.contactpro.contactpro.services;

import java.util.concurrent.atomic.AtomicInteger;

public class ContactSequenceGenerator {

    private static final ContactSequenceGenerator instance;

    private final AtomicInteger counter = new AtomicInteger(0);

    private ContactSequenceGenerator(){}

    // Static block runs once at class load; wraps construction in try/catch
    static {
        try {
            instance = new ContactSequenceGenerator();
        } catch (Exception e) {
            // Convert any checked exception into RuntimeException so class loading fails fast
            throw new RuntimeException("Exception occurred in creating singleton instance");
        }
    }

    public static ContactSequenceGenerator getInstance() {
        return instance;
    }

    /** Returns the next id in the sequence (1, 2, 3, ...). Thread-safe. */
    public int nextId() {
        return counter.incrementAndGet();
    }
}
