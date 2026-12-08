package org.example.charging;


import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.NoSuchElementException;

/** A station is configured incrementally, with at most five points. */
public final class Station {
    private final int stationId;
    private final String name;
    private final String address;
    private final List<ChargingPoint> points = new ArrayList<>();
    private Tariff tariff;

    Station(int stationId, String name, String address) {
        this.stationId = stationId;
        this.name = Checks.required(name, "Station name is required");
        this.address = Checks.required(address, "Address is required");
    }

    public int getStationId() { return stationId; }
    public String getName() { return name; }
    public String getAddress() { return address; }
    public List<ChargingPoint> getChargingPoints() { return List.copyOf(points); }

    public ChargingPoint addChargingPoint(ChargingMode mode) {
        return addChargingPoint(mode, ChargingPointStatus.AVAILABLE);
    }

    public ChargingPoint addChargingPoint(ChargingMode mode, ChargingPointStatus status) {
        if (mode == null) throw new IllegalArgumentException("Charging mode is required");
        if (points.size() >= 5) throw new IllegalStateException("A station supports at most 5 charging points");
        ChargingPoint point = new ChargingPoint(points.size() + 1, mode, status);
        points.add(point);
        return point;
    }

    public ChargingPoint findChargingPoint(int pointId) {
        return points.stream().filter(p -> p.getPointId() == pointId).findFirst()
                .orElseThrow(() -> new NoSuchElementException("Charging point not found: " + pointId));
    }

    public boolean hasTariffs() { return tariff != null; }

    public Tariff getTariff() {
        if (tariff == null) throw new IllegalStateException("Tariffs have not been set");
        return tariff;
    }

    public void initializePrices(BigDecimal kwhAc, BigDecimal kwhDc, BigDecimal parkAc, BigDecimal parkDc) {
        if (tariff != null) throw new IllegalStateException("Tariffs are already initialized");
        tariff = new Tariff(kwhAc, kwhDc, parkAc, parkDc);
    }
    @Override
    public String toString() {
        return stationId + " | " + name + " | " + address + " | "
                + (tariff == null ? "Tariffs not set" : "AC " + tariff.pricePerKwhAc()
                + " EUR/kWh + " + tariff.parkingPerMinAc() + " EUR/min | DC "
                + tariff.pricePerKwhDc() + " EUR/kWh + " + tariff.parkingPerMinDc() + " EUR/min")
                + " | points: " + points;
    }
}
