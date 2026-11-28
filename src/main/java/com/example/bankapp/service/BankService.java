package com.example.bankapp.service;

import com.example.bankapp.exception.AccountNotFoundException;
import com.example.bankapp.exception.BankException;
import com.example.bankapp.exception.InsufficientBalanceException;
import com.example.bankapp.model.BankTransaction;
import com.example.bankapp.model.Customer;
import com.example.bankapp.model.TransactionStatus;
import com.example.bankapp.repository.BankTransactionRepository;
import com.example.bankapp.repository.CustomerRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class BankService {

    private static final BigDecimal FEE_RATE = new BigDecimal("0.01");

    private final CustomerRepository customerRepository;
    private final BankTransactionRepository bankTransactionRepository;
    private final TransactionAuditService transactionAuditService;

    public List<Customer> getAllCustomers() {
        return customerRepository.findAll();
    }

    public List<Customer> searchCustomers(String keyword) {
        if (keyword == null || keyword.isBlank()) {
            return getAllCustomers();
        }
        return customerRepository.findByFullNameContainingIgnoreCaseOrderByFullNameAsc(keyword.trim());
    }

    public Customer findCustomer(String accountNumber) {
        return customerRepository.findByAccountNumber(accountNumber)
                .orElseThrow(() -> new AccountNotFoundException(accountNumber));
    }

    @Transactional
    public Customer addCustomer(Customer customer) {
        if (customerRepository.existsByAccountNumber(customer.getAccountNumber())) {
            throw new BankException("Account " + customer.getAccountNumber() + " already exists");
        }
        customer.setBalance(normalize(customer.getBalance()));
        return customerRepository.save(customer);
    }

    @Transactional
    public void deposit(String accountNumber, BigDecimal amount) {
        validateAmount(amount);
        Customer customer = findCustomer(accountNumber);
        customer.setBalance(normalize(customer.getBalance().add(normalize(amount))));
    }

    @Transactional
    public void withdraw(String accountNumber, BigDecimal amount) {
        validateAmount(amount);
        Customer customer = findCustomer(accountNumber);
        BigDecimal withdrawal = normalize(amount);
        if (customer.getBalance().compareTo(withdrawal) < 0) {
            throw new InsufficientBalanceException(accountNumber);
        }
        customer.setBalance(normalize(customer.getBalance().subtract(withdrawal)));
    }

    @Transactional(rollbackFor = Exception.class)
    public void transfer(String fromAccount, String toAccount,
                         BigDecimal amount, boolean simulateFailure) {
        validateAmount(amount);
        if (fromAccount.equals(toAccount)) {
            throw new BankException("Sender and receiver accounts must be different");
        }

        Customer sender = findCustomer(fromAccount);
        Customer receiver = findCustomer(toAccount);
        BigDecimal transferAmount = normalize(amount);
        BigDecimal fee = normalize(transferAmount.multiply(FEE_RATE));
        BigDecimal totalDebit = normalize(transferAmount.add(fee));

        if (sender.getBalance().compareTo(totalDebit) < 0) {
            InsufficientBalanceException failure = new InsufficientBalanceException(fromAccount);
            transactionAuditService.recordFailure(fromAccount, toAccount, transferAmount,
                    failure.getMessage());
            throw failure;
        }

        sender.setBalance(normalize(sender.getBalance().subtract(totalDebit)));

        if (simulateFailure) {
            transactionAuditService.recordFailure(fromAccount, toAccount, transferAmount,
                    "Simulated system failure after withdrawal - transfer rolled back");
            throw new BankException("Simulated system failure - transaction rolled back");
        }

        receiver.setBalance(normalize(receiver.getBalance().add(transferAmount)));

        Customer bank = customerRepository.findByAccountNumber("999999")
                .orElseGet(() -> customerRepository.save(
                        new Customer("Bank Fees", "fees@bank.local", "999999", BigDecimal.ZERO)));
        bank.setBalance(normalize(bank.getBalance().add(fee)));

        bankTransactionRepository.save(new BankTransaction(
                fromAccount,
                toAccount,
                transferAmount,
                TransactionStatus.SUCCESS,
                "Transfer completed. 1% fee: LKR " + fee));
    }

    public BigDecimal getTotalBalance() {
        return normalize(customerRepository.sumBalances());
    }

    public List<BankTransaction> getLatestTransactions() {
        return bankTransactionRepository.findTop20ByOrderByCreatedAtDesc();
    }

    public long countSuccessfulTransactions() {
        return bankTransactionRepository.countByStatus(TransactionStatus.SUCCESS);
    }

    public long countFailedTransactions() {
        return bankTransactionRepository.countByStatus(TransactionStatus.FAILED);
    }

    public List<BankTransaction> getLargeTransfers(BigDecimal minimum) {
        return bankTransactionRepository.findSuccessfulLargeTransfers(normalize(minimum));
    }

    public List<BankTransaction> getAccountHistory(String accountNumber) {
        findCustomer(accountNumber);
        return bankTransactionRepository.findAccountHistory(accountNumber);
    }

    public BigDecimal getTotalSent(String accountNumber) {
        BigDecimal total = bankTransactionRepository.sumSuccessfulSentByAccount(accountNumber);
        return normalize(total == null ? BigDecimal.ZERO : total);
    }

    private void validateAmount(BigDecimal amount) {
        if (amount == null || amount.compareTo(new BigDecimal("0.01")) < 0) {
            throw new BankException("Amount must be at least 0.01");
        }
    }

    private BigDecimal normalize(BigDecimal value) {
        return (value == null ? BigDecimal.ZERO : value).setScale(2, RoundingMode.HALF_UP);
    }
}
