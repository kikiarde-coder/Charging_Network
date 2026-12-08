package org.example.charging;


import java.math.BigDecimal;
import java.util.Locale;

/** Registered customer. Payments and ledger operations belong to the next iteration. */
public final class Customer {
    private final int customerId;
    private final String name;
    private final String email;
    private final PasswordHash password;

    Customer(int customerId, String name, String email, String password) {
        this.customerId = customerId;
        this.name = Checks.required(name, "Customer name is required");
        this.email = normalizeEmail(email);
        this.password = new PasswordHash(password);
    }

    static String normalizeEmail(String email) {
        String normalized = Checks.required(email, "Invalid email").toLowerCase(Locale.ROOT);
        if (!normalized.matches("[^\\s@]+@[^\\s@]+\\.[^\\s@]+"))
            throw new IllegalArgumentException("Invalid email");
        return normalized;
    }

    public int getCustomerId() { return customerId; }
    public String getName() { return name; }
    public String getEmail() { return email; }
    public BigDecimal getBalance() { return BigDecimal.ZERO; }
    @Override
    public String toString() {
        return customerId + " | " + name + " | " + email + " | balance EUR " + getBalance();
    }
}
