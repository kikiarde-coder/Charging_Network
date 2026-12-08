package org.example.charging;


/** Shared validation, applied before changing domain state. */
final class Checks {
    private Checks() { }

    static String required(String value, String message) {
        if (value == null || value.isBlank()) throw new IllegalArgumentException(message);
        return value.trim();
    }
}
