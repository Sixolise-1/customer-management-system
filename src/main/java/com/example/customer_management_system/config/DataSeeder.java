package com.example.customer_management_system.config;

import com.example.customer_management_system.model.Customer;
import com.example.customer_management_system.repository.CustomerRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@Profile("!prod")   // never seeds in production
public class DataSeeder implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(DataSeeder.class);

    private final CustomerRepository customerRepository;

    public DataSeeder(CustomerRepository customerRepository) {
        this.customerRepository = customerRepository;
    }

    @Override
    public void run(String... args) {
        if (customerRepository.count() > 0) {
            log.info("Customer table already has data — skipping seeding.");
            return;
        }

        List<Customer> seed = List.of(
                customer("Ada", "Lovelace", "ada@example.com",
                        "+27 555 0101", "Analytical Engines", "ACTIVE"),
                customer("Grace", "Hopper", "grace@example.com",
                        "+27 555 0102", "Compilers Inc", "ACTIVE"),
                customer("Alan", "Turing", "alan@example.com",
                        "+27 555 0103", "Bletchley Labs", "LEAD"),
                customer("Katherine", "Johnson", "katherine@example.com",
                        "+27 555 0104", "Orbital Mechanics", "ACTIVE"),
                customer("Linus", "Torvalds", "linus@example.com",
                        "+27 555 0105", "Open Source", "INACTIVE"),
                customer("Margaret", "Hamilton", "margaret@example.com",
                        "+27 555 0106", "Analytical Engines", "LEAD")
        );

        customerRepository.saveAll(seed);
        log.info("Seeded {} sample customers.", seed.size());
    }

    private Customer customer(String first, String last, String email,
                              String phone, String company, String status) {
        Customer c = new Customer();
        c.setFirstName(first);
        c.setLastName(last);
        c.setEmail(email);
        c.setPhone(phone);
        c.setCompany(company);
        c.setStatus(status);
        return c;
    }
}