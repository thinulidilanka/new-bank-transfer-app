package com.example.bankapp.config;

import com.example.bankapp.model.Customer;
import com.example.bankapp.repository.CustomerRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

@Component
@RequiredArgsConstructor
public class DataLoader implements CommandLineRunner {

    private final CustomerRepository customerRepository;

    @Override
    public void run(String... args) {
        if (customerRepository.count() != 0) {
            return;
        }

        customerRepository.save(new Customer("Nimal Perera", "nimal@example.com", "100001",
                new BigDecimal("50000.00")));
        customerRepository.save(new Customer("Kamal Silva", "kamal@example.com", "100002",
                new BigDecimal("35000.00")));
        customerRepository.save(new Customer("Sanduni Fernando", "sanduni@example.com", "100003",
                new BigDecimal("75000.00")));
        customerRepository.save(new Customer("Bank Fees", "fees@bank.local", "999999",
                BigDecimal.ZERO));
    }
}
