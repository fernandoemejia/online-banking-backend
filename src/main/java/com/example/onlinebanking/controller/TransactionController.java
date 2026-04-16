package com.example.onlinebanking.controller;

import com.example.onlinebanking.model.Transaction;
import com.example.onlinebanking.service.BankingService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/transactions")
public class TransactionController {

    private final BankingService bankingService;

    public TransactionController(BankingService bankingService) {
        this.bankingService = bankingService;
    }

    @GetMapping
    public List<Transaction> getAllTransactions() {
        return bankingService.getAllTransactions();
    }
}
