package org.example.charging;


import java.math.BigDecimal;

/** Immutable EUR rates: energy per kWh, parking per minute. */
public record Tariff(BigDecimal pricePerKwhAc, BigDecimal pricePerKwhDc,
                     BigDecimal parkingPerMinAc, BigDecimal parkingPerMinDc) {
    public Tariff {
        validate(pricePerKwhAc);
        validate(pricePerKwhDc);
        validate(parkingPerMinAc);
        validate(parkingPerMinDc);
    }

    private static void validate(BigDecimal value) {
        if (value == null) throw new IllegalArgumentException("Tariff is required");
        if (value.signum() < 0) throw new IllegalArgumentException("Tariffs must not be negative");
    }

    public BigDecimal energyRate(ChargingMode mode) {
        if (mode == null) throw new IllegalArgumentException("Charging mode is required");
        return mode == ChargingMode.AC ? pricePerKwhAc : pricePerKwhDc;
    }

    public BigDecimal parkingRate(ChargingMode mode) {
        if (mode == null) throw new IllegalArgumentException("Charging mode is required");
        return mode == ChargingMode.AC ? parkingPerMinAc : parkingPerMinDc;
    }
}
