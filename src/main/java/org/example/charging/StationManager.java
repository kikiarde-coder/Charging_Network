package org.example.charging;


import java.util.ArrayList;
import java.util.List;
import java.util.NoSuchElementException;

/** In-memory station registry. IDs are allocated only after successful validation. */
public final class StationManager {
    private final List<Station> stations = new ArrayList<>();

    public Station addStation(String name, String address) {
        Station station = new Station(stations.size() + 1, name, address);
        stations.add(station);
        return station;
    }

    public Station findStation(int stationId) {
        return stations.stream().filter(s -> s.getStationId() == stationId).findFirst()
                .orElseThrow(() -> new NoSuchElementException("Station not found: " + stationId));
    }

    public List<Station> listStations() { return List.copyOf(stations); }
}
