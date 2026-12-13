
package com.contactpro.contactpro.services;

public class SequenceGenerator {

    private static final SequenceGenerator instance;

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
}
