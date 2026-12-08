package org.example.charging;

import java.math.BigDecimal;

/** Fictional examples for a demo; independent of Cucumber and the test source tree. */
public final class DemoData {
    private DemoData() { }

    private static final String[][] STATIONS = {
        {"Wien Mitte", "Landstrasser Hauptstrasse 1, Wien", "AC,DC"},
        {"Wien Nord", "Prager Strasse 10, Wien", "AC,AC,DC"},
        {"Wien West", "Huetteldorfer Strasse 20, Wien", "AC,AC,DC,DC"},
        {"Graz Zentrum", "Herrengasse 5, Graz", "AC,AC,AC,DC,DC"},
        {"Linz Zentrum", "Landstrasse 12, Linz", "AC,DC"},
        {"Salzburg Nord", "Linzer Bundesstrasse 30, Salzburg", "AC,DC,DC"},
        {"Innsbruck Ost", "Amraser Strasse 40, Innsbruck", "AC,AC,DC,DC"},
        {"Klagenfurt See", "Villacher Strasse 50, Klagenfurt", "AC,AC,AC,DC,DC"},
        {"St Poelten", "Mariazeller Strasse 60, St Poelten", "AC,DC"},
        {"Bregenz Hafen", "Seestrasse 7, Bregenz", "AC,AC,DC"},
    };
    private static final String[][] CUSTOMERS = {
        {"Anna Berger", "anna@example.test"},
        {"Ben Huber", "ben@example.test"},
        {"Clara Wolf", "clara@example.test"},
        {"David Steiner", "david@example.test"},
        {"Eva Gruber", "eva@example.test"},
    };

    public static void populate(StationManager network, CustomerManager accounts) {
        for (String[] row : STATIONS) {
            Station station = network.addStation(row[0], row[1]);
            for (String mode : row[2].split(",")) {
                ChargingPointStatus status = ChargingPointStatus.AVAILABLE;
                if (station.getStationId() == 1 && station.getChargingPoints().size() == 1)
                    status = ChargingPointStatus.OCCUPIED;
                if (station.getStationId() == 2 && station.getChargingPoints().isEmpty())
                    status = ChargingPointStatus.OUT_OF_ORDER;
                station.addChargingPoint(ChargingMode.parse(mode), status);
            }
            station.initializePrices(new BigDecimal("0.30"), new BigDecimal("0.50"),
                    new BigDecimal("0.02"), new BigDecimal("0.04"));
        }
        for (String[] row : CUSTOMERS) accounts.register(row[0], row[1], "DemoPass123!");
    }
}
