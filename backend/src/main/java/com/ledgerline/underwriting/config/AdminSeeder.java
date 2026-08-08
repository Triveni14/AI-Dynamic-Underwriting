package com.ledgerline.underwriting.config;

import com.ledgerline.underwriting.model.Customer;
import com.ledgerline.underwriting.model.Role;
import com.ledgerline.underwriting.repository.CustomerRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

/**
 * Creates a default admin account on first startup so the Admin Dashboard
 * is reachable without a manual database insert. Override the credentials
 * via ADMIN_EMAIL / ADMIN_PASSWORD env vars before running in production.
 */
@Component
public class AdminSeeder implements CommandLineRunner {

    private final CustomerRepository customerRepository;
    private final PasswordEncoder passwordEncoder;

    @Value("${app.admin.email}")
    private String adminEmail;

    @Value("${app.admin.password}")
    private String adminPassword;

    public AdminSeeder(CustomerRepository customerRepository, PasswordEncoder passwordEncoder) {
        this.customerRepository = customerRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) {
        if (customerRepository.existsByEmail(adminEmail)) return;

        Customer admin = new Customer(
                "Administrator",
                adminEmail,
                passwordEncoder.encode(adminPassword),
                null,
                Role.ADMIN
        );
        customerRepository.save(admin);
        System.out.println("Seeded default admin account: " + adminEmail);
    }
}
