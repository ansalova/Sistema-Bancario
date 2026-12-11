
package com.bancario.controller;

import com.bancario.entity.BankTransaction;
import com.bancario.service.TransactionService;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;

@RestController
@RequestMapping("/api/transacciones")
public class TransactionController {

    private final TransactionService transactionService;

    public TransactionController(TransactionService transactionService) {
        this.transactionService = transactionService;
    }

    // Realizar depósito
    @PostMapping("/deposito")
    public ResponseEntity<BankTransaction> deposit(
            @RequestParam Long accountId,
            @RequestParam BigDecimal amount,
            @RequestParam(required = false) String description) {

        BankTransaction transaction =
                transactionService.deposit(accountId, amount, description);

        return ResponseEntity.status(HttpStatus.CREATED).body(transaction);
    }

    // Realizar retiro
    @PostMapping("/retiro")
    public ResponseEntity<BankTransaction> withdraw(
            @RequestParam Long accountId,
            @RequestParam BigDecimal amount,
            @RequestParam(required = false) String description) {

        BankTransaction transaction =
                transactionService.withdraw(accountId, amount, description);

        return ResponseEntity.status(HttpStatus.CREATED).body(transaction);
    }

    // Realizar transferencia
    @PostMapping("/transferencia")
    public ResponseEntity<BankTransaction> transfer(
            @RequestParam Long sourceAccountId,
            @RequestParam Long destinationAccountId,
            @RequestParam BigDecimal amount,
            @RequestParam(required = false) String description) {

        BankTransaction transaction = transactionService.transfer(
                sourceAccountId,
                destinationAccountId,
                amount,
                description
        );

        return ResponseEntity.status(HttpStatus.CREATED).body(transaction);
    }
}
