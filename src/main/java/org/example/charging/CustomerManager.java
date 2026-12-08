package org.example.charging;


import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.NoSuchElementException;

/** Customer registry. */
public final class CustomerManager {
    private final List<Customer> customers = new ArrayList<>();

    public Customer register(String name, String email, String password) {
        String normalized = Customer.normalizeEmail(email);
        if (customers.stream().anyMatch(c -> c.getEmail().equals(normalized)))
            throw new IllegalArgumentException("Email is already registered");
        Customer customer = new Customer(customers.size() + 1, name, normalized, password);
        customers.add(customer);
        return customer;
    }

    public List<Customer> listCustomers() { return List.copyOf(customers); }

    public Customer findCustomer(int customerId) {
        return customers.stream().filter(c -> c.getCustomerId() == customerId).findFirst()
                .orElseThrow(() -> new NoSuchElementException("Customer not found: " + customerId));
    }

    public List<Customer> searchCustomers(String text) {
        if (text == null) throw new IllegalArgumentException("Search text is required");
        String query = text.trim().toLowerCase(Locale.ROOT);
        if (query.isEmpty()) return listCustomers();
        return customers.stream().filter(c -> c.getName().toLowerCase(Locale.ROOT).contains(query)
                || c.getEmail().contains(query)).toList();
    }
}
