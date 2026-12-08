package org.example.charging;


/** A point belongs to one station; its identifier is local to that station. */
public final class ChargingPoint {
    private final int pointId;
    private final ChargingMode mode;
    private final ChargingPointStatus status;

    ChargingPoint(int pointId, ChargingMode mode, ChargingPointStatus status) {
        if (pointId < 1) throw new IllegalArgumentException("Point ID must be positive");
        if (mode == null) throw new IllegalArgumentException("Charging mode is required");
        this.pointId = pointId;
        this.mode = mode;
        if (status == null) throw new IllegalArgumentException("Status is required");
        this.status = status;
    }

    public int getPointId() { return pointId; }
    public ChargingMode getMode() { return mode; }
    public ChargingPointStatus getStatus() { return status; }
    public boolean isAvailable() { return status == ChargingPointStatus.AVAILABLE; }

    @Override
    public String toString() {
        return "Point " + pointId + ": " + mode + ", " + status;
    }
}
