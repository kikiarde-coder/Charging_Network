package org.example.charging.steps;

import io.cucumber.datatable.DataTable;
import io.cucumber.java.en.*;
import org.example.charging.*;
import java.math.BigDecimal;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;

/** One instance per scenario: no shared/static state and no business logic in tests. */
public class ChargingSteps {
    private StationManager network;
    private CustomerManager accounts;
    private Station station;
    private Station other;
    private Customer customer;
    private List<Station> overview;
    private List<Customer> customerList;
    private List<Customer> searchResults;
    private List<Map<String, String>> stationRows;
    private List<Map<String, String>> customerRows;
    private Tariff displayed;
    private RuntimeException failure;

    @Given("an empty charging network")
    public void emptyNetwork() {
        network = new StationManager();
        accounts = new CustomerManager();
    }

    @When("the owner configures the following stations:")
    public void configure(DataTable table) {
        stationRows = table.asMaps();
        for (Map<String, String> row : stationRows) {
            Station added = network.addStation(row.get("name"), row.get("address"));
            for (String mode : row.get("modes").split(",")) added.addChargingPoint(ChargingMode.parse(mode));
        }
    }

    @Then("the network contains {int} stations")
    public void stationCount(int count) { assertEquals(count, network.listStations().size()); }

    @Then("every station has between {int} and {int} charging points")
    public void pointRange(int min, int max) {
        assertFalse(network.listStations().isEmpty());
        for (Station s : network.listStations())
            assertTrue(s.getChargingPoints().size() >= min && s.getChargingPoints().size() <= max, s.getName());
    }

    @Then("all station identifiers are distinct")
    public void distinctStationIds() {
        assertEquals(network.listStations().size(), network.listStations().stream().map(Station::getStationId).distinct().count());
    }

    @Then("all configured station details and point modes are retained")
    public void configuredDetails() {
        assertEquals(stationRows.size(), network.listStations().size());
        for (int i = 0; i < stationRows.size(); i++) {
            Station actual = network.listStations().get(i);
            Map<String, String> expected = stationRows.get(i);
            assertEquals(expected.get("name"), actual.getName());
            assertEquals(expected.get("address"), actual.getAddress());
            assertEquals(Arrays.asList(expected.get("modes").split(",")),
                    actual.getChargingPoints().stream().map(p -> p.getMode().name()).toList());
            assertSame(actual, network.findStation(actual.getStationId()));
        }
    }

    @When("the owner lists stations")
    @When("the customer lists stations")
    public void listStations() { overview = network.listStations(); }

    @Then("the station overview is empty")
    public void emptyOverview() { assertNotNull(overview); assertTrue(overview.isEmpty()); }

    @Given("station {string} at {string}")
    public void addStation(String name, String address) { station = network.addStation(name, address); }

    @When("the owner tries to add station {string} at {string}")
    public void invalidStation(String name, String address) { attempt(() -> network.addStation(name, address)); }

    private void attempt(Runnable action) {
        failure = null;
        try { action.run(); } catch (RuntimeException ex) { failure = ex; }
    }

    @Then("the operation is rejected with {string}")
    public void rejected(String message) {
        assertNotNull(failure, "The invalid operation unexpectedly succeeded");
        assertEquals(message, failure.getMessage());
    }

    @When("the owner adds an {string} charging point")
    @When("the owner adds a {string} charging point")
    public void addPoint(String mode) { station.addChargingPoint(ChargingMode.parse(mode)); }

    @When("the owner tries to add a {string} charging point")
    public void invalidPoint(String mode) { attempt(() -> addPoint(mode)); }

    @Given("the station has {int} AC charging points")
    public void points(int count) { for (int i = 0; i < count; i++) station.addChargingPoint(ChargingMode.AC); }

    @Then("the station has point modes {string}")
    public void pointModes(String expected) {
        assertEquals(Arrays.asList(expected.split(",")), station.getChargingPoints().stream().map(p -> p.getMode().name()).toList());
    }

    @Then("both points have distinct identifiers and are available")
    public void pointIdentity() {
        assertEquals(2, station.getChargingPoints().size());
        assertEquals(2, station.getChargingPoints().stream().map(ChargingPoint::getPointId).distinct().count());
        assertTrue(station.getChargingPoints().stream().allMatch(ChargingPoint::isAvailable));
    }

    @Then("the station still has {int} charging points")
    public void unchangedPoints(int count) { assertEquals(count, station.getChargingPoints().size()); }

    private BigDecimal[] prices(String text) {
        return Arrays.stream(text.split(",")).map(BigDecimal::new).toArray(BigDecimal[]::new);
    }

    private void setPrices(Station target, String text) {
        BigDecimal[] p = prices(text);
        target.initializePrices(p[0], p[1], p[2], p[3]);
    }

    private void assertPrices(Tariff actual, String expected) {
        BigDecimal[] p = prices(expected);
        assertEquals(0, p[0].compareTo(actual.energyRate(ChargingMode.AC)));
        assertEquals(0, p[1].compareTo(actual.energyRate(ChargingMode.DC)));
        assertEquals(0, p[2].compareTo(actual.parkingRate(ChargingMode.AC)));
        assertEquals(0, p[3].compareTo(actual.parkingRate(ChargingMode.DC)));
    }

    @Given("station tariffs {string}")
    public void setPrices(String text) { setPrices(station, text); }

    @Given("another station {string} with tariffs {string}")
    public void another(String name, String text) {
        other = network.addStation(name, "Road 2");
        setPrices(other, text);
    }

    @Given("two stations with tariffs and mixed point statuses")
    public void mixedNetwork() {
        addStation("Central", "Road 1");
        setPrices("0.30,0.50,0.02,0.04");
        addPoint("AC"); station.addChargingPoint(ChargingMode.DC, ChargingPointStatus.OCCUPIED);
        another("North", "0.20,0.40,0.01,0.03");
        other.addChargingPoint(ChargingMode.AC, ChargingPointStatus.OUT_OF_ORDER);
        other.addChargingPoint(ChargingMode.DC);
    }

    @Then("the overview includes both stations, addresses, tariffs, modes and statuses")
    public void fullOverview() {
        assertNotNull(overview);
        assertEquals(List.of("Central", "North"), overview.stream().map(Station::getName).toList());
        assertEquals(List.of("Road 1", "Road 2"), overview.stream().map(Station::getAddress).toList());
        assertPrices(overview.get(0).getTariff(), "0.30,0.50,0.02,0.04");
        assertPrices(overview.get(1).getTariff(), "0.20,0.40,0.01,0.03");
        for (Station s : overview) assertEquals(List.of(ChargingMode.AC, ChargingMode.DC),
                s.getChargingPoints().stream().map(ChargingPoint::getMode).toList());
        assertEquals(List.of(ChargingPointStatus.AVAILABLE, ChargingPointStatus.OCCUPIED),
                overview.get(0).getChargingPoints().stream().map(ChargingPoint::getStatus).toList());
        assertEquals(List.of(ChargingPointStatus.OUT_OF_ORDER, ChargingPointStatus.AVAILABLE),
                overview.get(1).getChargingPoints().stream().map(ChargingPoint::getStatus).toList());
    }

    @Given("the following registered customers:")
    public void registerCustomers(DataTable table) {
        customerRows = table.asMaps();
        for (Map<String, String> row : customerRows)
            accounts.register(row.get("name"), row.get("email"), row.get("password"));
    }

    @When("the owner lists customers")
    public void listCustomers() { customerList = accounts.listCustomers(); }

    @Then("the customer list contains {int} customers with the registered details")
    public void customerList(int expected) {
        assertEquals(expected, customerList.size());
        for (int i = 0; i < expected; i++) {
            assertEquals(customerRows.get(i).get("name"), customerList.get(i).getName());
            assertEquals(customerRows.get(i).get("email"), customerList.get(i).getEmail());
            assertSame(customerList.get(i), accounts.findCustomer(customerList.get(i).getCustomerId()));
        }
    }

    @Then("all customer identifiers are distinct")
    public void distinctCustomers() {
        assertEquals(customerList.size(), customerList.stream().map(Customer::getCustomerId).distinct().count());
    }

    @When("the owner searches customers for {string}")
    public void search(String text) { searchResults = accounts.searchCustomers(text); }

    @Then("the search returns only {string}")
    public void searchMatch(String email) { assertEquals(List.of(email), searchResults.stream().map(Customer::getEmail).toList()); }

    @Then("the customer search is empty")
    public void emptySearch() { assertNotNull(searchResults); assertTrue(searchResults.isEmpty()); }

    @Then("the search contains {int} customers")
    public void searchSize(int count) { assertEquals(count, searchResults.size()); }

    @Given("customer {string} with email {string} and password {string}")
    @When("a customer registers as {string} with email {string} and password {string}")
    public void register(String name, String email, String password) { customer = accounts.register(name, email, password); }

    @When("a customer tries to register as {string} with email {string} and password {string}")
    public void invalidRegistration(String name, String email, String password) { attempt(() -> register(name, email, password)); }

    @Then("the new customer is {string} with email {string} and zero balance")
    public void registeredDetails(String name, String email) {
        assertEquals(name, customer.getName());
        assertEquals(email, customer.getEmail());
        assertEquals(0, BigDecimal.ZERO.compareTo(customer.getBalance()));
        assertSame(customer, accounts.findCustomer(customer.getCustomerId()));
    }

    @Then("there is {int} registered customer")
    public void registeredCount(int count) { assertEquals(count, accounts.listCustomers().size()); }

    @When("the customer reads station tariffs")
    public void readTariffs() { displayed = station.getTariff(); }

    @When("the customer tries to read station tariffs")
    public void invalidRead() { attempt(this::readTariffs); }

    @Then("the displayed tariffs are {string}")
    public void displayedPrices(String text) { assertNotNull(displayed); assertPrices(displayed, text); }
    @Then("station {int} point {int} is {string} and unavailable")
    public void unavailable(int stationId, int pointId, String expected) {
        ChargingPoint point = overview.stream().filter(st -> st.getStationId() == stationId)
                .findFirst().orElseThrow().findChargingPoint(pointId);
        assertEquals(expected, point.getStatus().name());
        assertFalse(point.isAvailable());
    }
    @Then("the station and charging point descriptions contain their details")
    public void stationDescriptions() {
        assertTrue(station.toString().contains(station.getName()));
        assertTrue(station.toString().contains(station.getAddress()));
        for (ChargingPoint point : station.getChargingPoints()) {
            assertTrue(station.toString().contains(point.toString()));
            assertTrue(point.toString().contains(point.getMode().name()));
            assertTrue(point.toString().contains(point.getStatus().name()));
        }
    }

    @Then("the customer description contains the registered name and email")
    public void customerDescription() {
        assertTrue(customer.toString().contains(customer.getName()));
        assertTrue(customer.toString().contains(customer.getEmail()));
        assertFalse(customer.toString().contains("DemoPass123!"));
    }
}
