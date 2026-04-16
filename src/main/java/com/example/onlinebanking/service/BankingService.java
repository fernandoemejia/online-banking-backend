package com.example.onlinebanking.service;

import com.example.onlinebanking.model.Account;
import com.example.onlinebanking.model.Transaction;
import com.example.onlinebanking.repository.AccountRepository;
import com.example.onlinebanking.repository.TransactionRepository;
import jakarta.annotation.PostConstruct;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class BankingService {

    private final AccountRepository accountRepository;
    private final TransactionRepository transactionRepository;

    public BankingService(AccountRepository accountRepository, TransactionRepository transactionRepository) {
        this.accountRepository = accountRepository;
        this.transactionRepository = transactionRepository;
    }

    public List<Account> getAllAccounts() {
        return accountRepository.findAll();
    }

    public List<Transaction> getAllTransactions() {
        return transactionRepository.findAll();
    }

    @Transactional
    public Account deposit(Long accountId, BigDecimal amount) {
        Account account = findAccount(accountId);
        account.setBalance(account.getBalance().add(amount));
        Transaction transaction = new Transaction("DEPOSIT", amount, LocalDateTime.now());
        account.addTransaction(transaction);
        accountRepository.save(account);
        return account;
    }

    @Transactional
    public Account withdraw(Long accountId, BigDecimal amount) {
        Account account = findAccount(accountId);
        if (account.getBalance().compareTo(amount) < 0) {
            throw new IllegalArgumentException("Insufficient funds");
        }
        account.setBalance(account.getBalance().subtract(amount));
        Transaction transaction = new Transaction("WITHDRAWAL", amount, LocalDateTime.now());
        account.addTransaction(transaction);
        accountRepository.save(account);
        return account;
    }

    @Transactional
    public void transfer(Long fromAccountId, Long toAccountId, BigDecimal amount) {
        if (fromAccountId.equals(toAccountId)) {
            throw new IllegalArgumentException("Cannot transfer to the same account");
        }

        Account fromAccount = findAccount(fromAccountId);
        Account toAccount = findAccount(toAccountId);

        if (fromAccount.getBalance().compareTo(amount) < 0) {
            throw new IllegalArgumentException("Insufficient funds for transfer");
        }

        fromAccount.setBalance(fromAccount.getBalance().subtract(amount));
        toAccount.setBalance(toAccount.getBalance().add(amount));

        Transaction withdrawal = new Transaction("TRANSFER_OUT", amount, LocalDateTime.now());
        Transaction deposit = new Transaction("TRANSFER_IN", amount, LocalDateTime.now());
        fromAccount.addTransaction(withdrawal);
        toAccount.addTransaction(deposit);

        accountRepository.save(fromAccount);
        accountRepository.save(toAccount);
    }

    private Account findAccount(Long accountId) {
        return accountRepository.findById(accountId)
                .orElseThrow(() -> new IllegalArgumentException("Account not found: " + accountId));
    }

    @PostConstruct
    public void initializeSampleAccounts() {
        if (accountRepository.count() == 0) {
            Account checking = new Account("Alice Johnson", new BigDecimal("5400.00"));
            Account savings = new Account("Bob Carter", new BigDecimal("8200.00"));
            accountRepository.save(checking);
            accountRepository.save(savings);
        }
    }
}
