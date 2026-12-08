package org.example.charging;

import org.junit.jupiter.api.Test;
import java.math.BigDecimal;
import java.util.NoSuchElementException;
import static org.junit.jupiter.api.Assertions.*;

/** Additional API boundary tests complement the business-facing feature files. */
class DomainContractTest {
    @Test
    void registryCollectionsCannotBeModifiedByCallers() {
        StationManager manager = new StationManager();
        Station station = manager.addStation("Central", "Road 1");
        station.addChargingPoint(ChargingMode.AC);
        assertThrows(UnsupportedOperationException.class, () -> manager.listStations().clear());
        assertThrows(UnsupportedOperationException.class, () -> station.getChargingPoints().clear());
        assertEquals(1, manager.listStations().size());
        assertEquals(1, station.getChargingPoints().size());
        CustomerManager accounts = new CustomerManager();
        accounts.register("Anna", "anna@example.test", "DemoPass123!");
        assertThrows(UnsupportedOperationException.class, () -> accounts.listCustomers().clear());
        assertThrows(UnsupportedOperationException.class, () -> accounts.searchCustomers("Anna").clear());
        assertEquals(1, accounts.listCustomers().size());
    }

    @Test
    void missingIdentifiersDoNotSilentlySelectAnotherObject() {
        StationManager manager = new StationManager();
        Station station = manager.addStation("Central", "Road 1");
        station.addChargingPoint(ChargingMode.AC);
        assertThrows(NoSuchElementException.class, () -> manager.findStation(999));
        assertThrows(NoSuchElementException.class, () -> station.findChargingPoint(999));
        assertThrows(NoSuchElementException.class, () -> new CustomerManager().findCustomer(999));
    }

    @Test
    void nullValuesCannotCorruptExistingDomainState() {
        Station station = new StationManager().addStation("Central", "Road 1");
        ChargingPoint point = station.addChargingPoint(ChargingMode.DC);
        assertThrows(IllegalArgumentException.class, () -> station.addChargingPoint(null));
        assertThrows(IllegalArgumentException.class, () -> station.addChargingPoint(ChargingMode.DC, null));
        assertEquals(1, station.getChargingPoints().size());
        assertTrue(point.isAvailable());
        station.initializePrices(BigDecimal.ONE, BigDecimal.TEN, BigDecimal.ZERO, BigDecimal.ZERO);
        Tariff original = station.getTariff();
        assertThrows(IllegalStateException.class,
                () -> station.initializePrices(BigDecimal.ONE, null, BigDecimal.ZERO, BigDecimal.ZERO));
        assertSame(original, station.getTariff());
    }

    @Test
    void invalidRegistrationDoesNotConsumeAnIdentifier() {
        CustomerManager accounts = new CustomerManager();
        assertThrows(IllegalArgumentException.class, () -> accounts.register("", "anna@example.test", "secret"));
        assertEquals(1, accounts.register("Anna", "anna@example.test", "secret").getCustomerId());
        assertEquals(1, accounts.listCustomers().size());
    }
    @Test
    void readableBusinessObjectsDoNotExposePasswords() {
        Station station = new StationManager().addStation("Central", "Road 1");
        ChargingPoint point = station.addChargingPoint(ChargingMode.AC);
        Customer customer = new CustomerManager().register("Anna", "anna@example.test", "Secret123");
        assertTrue(station.toString().contains("Central"));
        assertTrue(station.toString().contains(point.toString()));
        assertTrue(point.toString().contains("AVAILABLE"));
        assertTrue(customer.toString().contains("anna@example.test"));
        assertFalse(customer.toString().contains("Secret123"));
    }
}
