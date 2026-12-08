package org.example.charging;

/** Console demonstration, independent of acceptance tests. */
public final class Main {
    private Main() { }

    public static void main(String[] args) {
        StationManager network = new StationManager();
        CustomerManager accounts = new CustomerManager();
        DemoData.populate(network, accounts);
        System.out.println("EV Charging Network - Group 2 - MVP Part 1");
        System.out.println("Example network: " + network.listStations().size() + " stations, "
                + network.listStations().stream().mapToInt(s -> s.getChargingPoints().size()).sum()
                + " charging points, " + accounts.listCustomers().size() + " customers");
        System.out.println("\nO1/O2/O6/C4/C5: Stations, AC/DC charging points, initial tariffs and statuses");
        network.listStations().forEach(System.out::println);
        System.out.println("\nC1/O7: Registered customers");
        accounts.listCustomers().forEach(System.out::println);
        System.out.println("Search ANNA: " + accounts.searchCustomers("ANNA"));
        System.out.println("Search Nobody: " + accounts.searchCustomers("Nobody"));
        System.out.println("Clear search: " + accounts.searchCustomers(""));
        System.out.println("\nDemo complete. Data is kept in memory only.");
    }
}
