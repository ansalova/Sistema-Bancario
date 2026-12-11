
package com.bancario.service;

import com.bancario.entity.Account;
import com.bancario.entity.BankTransaction;
import com.bancario.entity.Movement;
import com.bancario.repository.AccountRepository;
import com.bancario.repository.BankTransactionRepository;
import com.bancario.repository.MovementRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;

@Service
public class TransactionService {

    private final AccountRepository accountRepository;
    private final BankTransactionRepository transactionRepository;
    private final MovementRepository movementRepository;

    public TransactionService(
            AccountRepository accountRepository,
            BankTransactionRepository transactionRepository,
            MovementRepository movementRepository) {
        this.accountRepository = accountRepository;
        this.transactionRepository = transactionRepository;
        this.movementRepository = movementRepository;
    }

    @Transactional
    public BankTransaction deposit(
            Long accountId, BigDecimal amount, String description) {

        validateAmount(amount);
        Account account = findActiveAccount(accountId);

        BankTransaction transaction = createTransaction(
                BankTransaction.TransactionType.DEPOSIT,
                amount, description);

        account.setBalance(account.getBalance().add(amount));
        accountRepository.save(account);

        saveMovement(account, transaction,
                Movement.MovementType.CREDIT, amount);

        return transaction;
    }

    @Transactional
    public BankTransaction withdraw(
            Long accountId, BigDecimal amount, String description) {

        validateAmount(amount);
        Account account = findActiveAccount(accountId);
        validateSufficientBalance(account, amount);

        BankTransaction transaction = createTransaction(
                BankTransaction.TransactionType.WITHDRAWAL,
                amount, description);

        account.setBalance(account.getBalance().subtract(amount));
        accountRepository.save(account);

        saveMovement(account, transaction,
                Movement.MovementType.DEBIT, amount);

        return transaction;
    }

    @Transactional
    public BankTransaction transfer(
            Long sourceAccountId,
            Long destinationAccountId,
            BigDecimal amount,
            String description) {

        validateAmount(amount);

        if (sourceAccountId.equals(destinationAccountId)) {
            throw new IllegalArgumentException(
                    "No se puede transferir a la misma cuenta.");
        }

        Account source = findActiveAccount(sourceAccountId);
        Account destination = findActiveAccount(destinationAccountId);

        validateSufficientBalance(source, amount);

        BankTransaction transaction = createTransaction(
                BankTransaction.TransactionType.TRANSFER,
                amount, description);

        source.setBalance(source.getBalance().subtract(amount));
        destination.setBalance(destination.getBalance().add(amount));

        accountRepository.save(source);
        accountRepository.save(destination);

        saveMovement(source, transaction,
                Movement.MovementType.DEBIT, amount);

        saveMovement(destination, transaction,
                Movement.MovementType.CREDIT, amount);

        return transaction;
    }

    private Account findActiveAccount(Long accountId) {
        Account account = accountRepository.findById(accountId)
                .orElseThrow(() ->
                        new IllegalArgumentException("Cuenta no encontrada."));

        if (account.getStatus() != Account.AccountStatus.ACTIVE) {
            throw new IllegalStateException("La cuenta no está activa.");
        }

        return account;
    }

    private void validateAmount(BigDecimal amount) {
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException(
                    "El valor debe ser mayor que cero.");
        }
    }

    private void validateSufficientBalance(
            Account account, BigDecimal amount) {

        if (account.getBalance().compareTo(amount) < 0) {
            throw new IllegalStateException(
                    "Saldo insuficiente.");
        }
    }

    private BankTransaction createTransaction(
            BankTransaction.TransactionType type,
            BigDecimal amount, String description) {

        BankTransaction transaction = new BankTransaction();
        transaction.setTransactionType(type);
        transaction.setAmount(amount);
        transaction.setDescription(description);

        return transactionRepository.save(transaction);
    }

    private void saveMovement(
            Account account,
            BankTransaction transaction,
            Movement.MovementType type,
            BigDecimal amount) {

        Movement movement = new Movement();
        movement.setAccount(account);
        movement.setTransaction(transaction);
        movement.setMovementType(type);
        movement.setAmount(amount);

        movementRepository.save(movement);
    }
}
