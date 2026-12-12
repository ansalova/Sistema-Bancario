
package com.bancario.service;

import com.bancario.entity.Account;
import com.bancario.entity.BankTransaction;
import com.bancario.entity.Movement;

import com.bancario.repository.AccountRepository;
import com.bancario.repository.BankTransactionRepository;
import com.bancario.repository.MovementRepository;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TransactionServiceTest {

    @Mock
    private AccountRepository accountRepository;

    @Mock
    private BankTransactionRepository transactionRepository;

    @Mock
    private MovementRepository movementRepository;

    @InjectMocks
    private TransactionService transactionService;

    // Crear una cuenta activa para reutilizar en las pruebas
    private Account createActiveAccount(String balance) {
        Account account = new Account();

        account.setStatus(Account.AccountStatus.ACTIVE);
        account.setBalance(new BigDecimal(balance));

        return account;
    }

    // PRUEBA 1: Realizar depósito correctamente
    @Test
    void shouldDepositSuccessfully() {

        Account account = createActiveAccount("500000");

        when(accountRepository.findById(1L))
                .thenReturn(Optional.of(account));

        when(transactionRepository.save(any(BankTransaction.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        BankTransaction result = transactionService.deposit(
                1L,
                new BigDecimal("100000"),
                "Depósito de prueba"
        );

        assertEquals(0,
                account.getBalance().compareTo(new BigDecimal("600000")));

        assertEquals(
                BankTransaction.TransactionType.DEPOSIT,
                result.getTransactionType()
        );

        ArgumentCaptor<Movement> captor =
                ArgumentCaptor.forClass(Movement.class);

        verify(movementRepository).save(captor.capture());

        Movement movement = captor.getValue();

        assertEquals(Movement.MovementType.CREDIT,
                movement.getMovementType());

        assertEquals(0,
                movement.getAmount().compareTo(new BigDecimal("100000")));

        verify(accountRepository).save(account);
    }

    // PRUEBA 2: Realizar retiro correctamente
    @Test
    void shouldWithdrawSuccessfully() {

        Account account = createActiveAccount("500000");

        when(accountRepository.findById(1L))
                .thenReturn(Optional.of(account));

        when(transactionRepository.save(any(BankTransaction.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        BankTransaction result = transactionService.withdraw(
                1L,
                new BigDecimal("100000"),
                "Retiro de prueba"
        );

        assertEquals(0,
                account.getBalance().compareTo(new BigDecimal("400000")));

        assertEquals(
                BankTransaction.TransactionType.WITHDRAWAL,
                result.getTransactionType()
        );

        ArgumentCaptor<Movement> captor =
                ArgumentCaptor.forClass(Movement.class);

        verify(movementRepository).save(captor.capture());

        Movement movement = captor.getValue();

        assertEquals(Movement.MovementType.DEBIT,
                movement.getMovementType());

        verify(accountRepository).save(account);
    }

    // PRUEBA 3: Rechazar retiro sin saldo suficiente
    @Test
    void shouldNotWithdrawWithInsufficientBalance() {

        Account account = createActiveAccount("50000");

        when(accountRepository.findById(1L))
                .thenReturn(Optional.of(account));

        assertThrows(IllegalStateException.class,
                () -> transactionService.withdraw(
                        1L,
                        new BigDecimal("100000"),
                        "Retiro de prueba"
                ));

        assertEquals(0,
                account.getBalance().compareTo(new BigDecimal("50000")));

        verify(accountRepository, never()).save(any(Account.class));
        verifyNoInteractions(transactionRepository, movementRepository);
    }

    // PRUEBA 4: Realizar transferencia correctamente
    @Test
    void shouldTransferSuccessfully() {

        Account source = createActiveAccount("500000");
        Account destination = createActiveAccount("200000");

        when(accountRepository.findById(1L))
                .thenReturn(Optional.of(source));

        when(accountRepository.findById(2L))
                .thenReturn(Optional.of(destination));

        when(transactionRepository.save(any(BankTransaction.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        BankTransaction result = transactionService.transfer(
                1L,
                2L,
                new BigDecimal("100000"),
                "Transferencia de prueba"
        );

        // Comprobar los saldos
        assertEquals(0,
                source.getBalance().compareTo(new BigDecimal("400000")));

        assertEquals(0,
                destination.getBalance().compareTo(new BigDecimal("300000")));

        assertEquals(
                BankTransaction.TransactionType.TRANSFER,
                result.getTransactionType()
        );

        // Comprobar que se registraron dos movimientos
        ArgumentCaptor<Movement> captor =
                ArgumentCaptor.forClass(Movement.class);

        verify(movementRepository, times(2)).save(captor.capture());

        List<Movement> movements = captor.getAllValues();

        // Débito para la cuenta de origen
        assertEquals(Movement.MovementType.DEBIT,
                movements.get(0).getMovementType());

        // Crédito para la cuenta de destino
        assertEquals(Movement.MovementType.CREDIT,
                movements.get(1).getMovementType());

        // Ambos movimientos corresponden a la misma transacción
        assertSame(result, movements.get(0).getTransaction());
        assertSame(result, movements.get(1).getTransaction());

        verify(accountRepository).save(source);
        verify(accountRepository).save(destination);
        verify(transactionRepository).save(any(BankTransaction.class));
    }

    // PRUEBA 5: Rechazar transferencia a la misma cuenta
    @Test
    void shouldNotTransferToSameAccount() {

        assertThrows(IllegalArgumentException.class,
                () -> transactionService.transfer(
                        1L,
                        1L,
                        new BigDecimal("100000"),
                        "Transferencia de prueba"
                ));

        verifyNoInteractions(
                accountRepository,
                transactionRepository,
                movementRepository
        );
    }

    // PRUEBA 6: Rechazar monto igual a cero
    @Test
    void shouldNotAcceptZeroAmount() {

        assertThrows(IllegalArgumentException.class,
                () -> transactionService.deposit(
                        1L,
                        BigDecimal.ZERO,
                        "Depósito de prueba"
                ));

        verifyNoInteractions(
                accountRepository,
                transactionRepository,
                movementRepository
        );
    }

    // PRUEBA 7: Rechazar monto nulo
    @Test
    void shouldNotAcceptNullAmount() {

        assertThrows(IllegalArgumentException.class,
                () -> transactionService.deposit(
                        1L,
                        null,
                        "Depósito de prueba"
                ));

        verifyNoInteractions(
                accountRepository,
                transactionRepository,
                movementRepository
        );
    }

    // PRUEBA 8: Rechazar operaciones en cuentas inactivas
    @Test
    void shouldNotDepositIntoInactiveAccount() {

        Account account = createActiveAccount("500000");

        account.setStatus(Account.AccountStatus.INACTIVE);

        when(accountRepository.findById(1L))
                .thenReturn(Optional.of(account));

        assertThrows(IllegalStateException.class,
                () -> transactionService.deposit(
                        1L,
                        new BigDecimal("100000"),
                        "Depósito de prueba"
                ));

        verify(accountRepository, never()).save(any(Account.class));
        verifyNoInteractions(transactionRepository, movementRepository);
    }
}
