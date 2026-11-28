package com.example.bankapp.repository;

import com.example.bankapp.model.BankTransaction;
import com.example.bankapp.model.TransactionStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.util.List;

public interface BankTransactionRepository
        extends JpaRepository<BankTransaction, Long> {
    List<BankTransaction> findTop20ByOrderByCreatedAtDesc();

    long countByStatus(TransactionStatus status);

    @Query("""
        select t from BankTransaction t
        where t.status = com.example.bankapp.model.TransactionStatus.SUCCESS
          and t.amount >= :minimum
        order by t.createdAt desc
        """)
    List<BankTransaction> findSuccessfulLargeTransfers(@Param("minimum") BigDecimal minimum);

    @Query("""
        select t from BankTransaction t
        where t.status = com.example.bankapp.model.TransactionStatus.SUCCESS
          and (t.fromAccount = :accountNumber or t.toAccount = :accountNumber)
        order by t.createdAt desc
        """)
    List<BankTransaction> findAccountHistory(@Param("accountNumber") String accountNumber);

    @Query("""
        select coalesce(sum(t.amount), 0) from BankTransaction t
        where t.status = com.example.bankapp.model.TransactionStatus.SUCCESS
          and t.fromAccount = :accountNumber
        """)
    BigDecimal sumSuccessfulSentByAccount(@Param("accountNumber") String accountNumber);
}