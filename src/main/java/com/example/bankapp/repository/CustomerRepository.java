package com.example.bankapp.repository;

import com.example.bankapp.model.Customer;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

public interface CustomerRepository extends JpaRepository<Customer, Long> {
    Optional<Customer> findByAccountNumber(String accountNumber);
    boolean existsByAccountNumber(String accountNumber);
    List<Customer> findByFullNameContainingIgnoreCaseOrderByFullNameAsc(String keyword);

    @Query("select coalesce(sum(c.balance), 0) from Customer c")
    BigDecimal sumBalances();
}
