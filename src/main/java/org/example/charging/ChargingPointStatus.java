package org.example.charging;


/** Owner-maintained availability; charging sessions are deferred to Part 2. */
public enum ChargingPointStatus {
    AVAILABLE, OCCUPIED, OUT_OF_ORDER;

    public static ChargingPointStatus parse(String value) {
        try { return valueOf(value); }
        catch (IllegalArgumentException | NullPointerException ex) {
            throw new IllegalArgumentException("Unsupported charging point status");
        }
    }
}
