package org.example.charging;


/** Supported physical charging modes. */
public enum ChargingMode {
    AC, DC;

    public static ChargingMode parse(String value) {
        try { return valueOf(value); }
        catch (IllegalArgumentException | NullPointerException ex) {
            throw new IllegalArgumentException("Unsupported charging mode");
        }
    }
}
