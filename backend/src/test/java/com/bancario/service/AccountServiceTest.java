
package com.bancario.service;

import com.bancario.entity.Account;
import com.bancario.entity.Customer;
import com.bancario.repository.AccountRepository;
import com.bancario.repository.CustomerRepository;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AccountServiceTest {

    @Mock
    private AccountRepository accountRepository;

    @Mock
    private CustomerRepository customerRepository;

    @InjectMocks
    private AccountService accountService;

    // PRUEBA 1: Crear una cuenta de ahorros
    @Test
    void shouldCreateSavingsAccountSuccessfully() {

        Long customerId = 1L;
        Customer customer = new Customer();

        when(customerRepository.findById(customerId))
                .thenReturn(Optional.of(customer));

        when(accountRepository.existsByAccountNumber(anyString()))
                .thenReturn(false);

        when(accountRepository.save(any(Account.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        Account result = accountService.create(
                Account.AccountType.SAVINGS,
                customerId,
                true
        );

        assertNotNull(result);
        assertEquals(Account.AccountType.SAVINGS, result.getAccountType());
        assertEquals(Account.AccountStatus.ACTIVE, result.getStatus());
        assertEquals(0, result.getBalance().compareTo(BigDecimal.ZERO));
        assertTrue(result.getGmfExempt());
        assertTrue(result.getAccountNumber().matches("^53\\d{8}$"));

        verify(accountRepository).save(any(Account.class));
    }

    // PRUEBA 2: Crear una cuenta corriente
    @Test
    void shouldCreateCheckingAccountSuccessfully() {

        Long customerId = 1L;
        Customer customer = new Customer();

        when(customerRepository.findById(customerId))
                .thenReturn(Optional.of(customer));

        when(accountRepository.existsByAccountNumber(anyString()))
                .thenReturn(false);

        when(accountRepository.save(any(Account.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        Account result = accountService.create(
                Account.AccountType.CHECKING,
                customerId,
                false
        );

        assertNotNull(result);
        assertEquals(Account.AccountType.CHECKING, result.getAccountType());
        assertFalse(result.getGmfExempt());
        assertTrue(result.getAccountNumber().matches("^33\\d{8}$"));
    }

    // PRUEBA 3: No crear cuenta si el cliente no existe
    @Test
    void shouldNotCreateAccountForNonExistingCustomer() {

        Long customerId = 99L;

        when(customerRepository.findById(customerId))
                .thenReturn(Optional.empty());

        assertThrows(IllegalArgumentException.class,
                () -> accountService.create(
                        Account.AccountType.SAVINGS,
                        customerId,
                        false
                ));

        verifyNoInteractions(accountRepository);
    }

    // PRUEBA 4: Activar una cuenta inactiva
    @Test
    void shouldActivateInactiveAccount() {

        Long accountId = 1L;
        Account account = new Account();

        account.setStatus(Account.AccountStatus.INACTIVE);

        when(accountRepository.findById(accountId))
                .thenReturn(Optional.of(account));

        when(accountRepository.save(account))
                .thenReturn(account);

        Account result = accountService.activate(accountId);

        assertEquals(Account.AccountStatus.ACTIVE, result.getStatus());

        verify(accountRepository).save(account);
    }

    // PRUEBA 5: Inactivar una cuenta activa
    @Test
    void shouldDeactivateActiveAccount() {

        Long accountId = 1L;
        Account account = new Account();

        account.setStatus(Account.AccountStatus.ACTIVE);

        when(accountRepository.findById(accountId))
                .thenReturn(Optional.of(account));

        when(accountRepository.save(account))
                .thenReturn(account);

        Account result = accountService.deactivate(accountId);

        assertEquals(Account.AccountStatus.INACTIVE, result.getStatus());

        verify(accountRepository).save(account);
    }

    // PRUEBA 6: No activar una cuenta cancelada
    @Test
    void shouldNotActivateCancelledAccount() {

        Long accountId = 1L;
        Account account = new Account();

        account.setStatus(Account.AccountStatus.CANCELLED);

        when(accountRepository.findById(accountId))
                .thenReturn(Optional.of(account));

        assertThrows(IllegalStateException.class,
                () -> accountService.activate(accountId));

        verify(accountRepository, never()).save(any(Account.class));
    }

    // PRUEBA 7: No cancelar una cuenta con saldo
    @Test
    void shouldNotCancelAccountWithBalance() {

        Long accountId = 1L;
        Account account = new Account();

        account.setBalance(new BigDecimal("100000"));

        when(accountRepository.findById(accountId))
                .thenReturn(Optional.of(account));

        assertThrows(IllegalStateException.class,
                () -> accountService.cancel(accountId));

        verify(accountRepository, never()).save(any(Account.class));
    }

    // PRUEBA 8: Cancelar una cuenta con saldo cero
    @Test
    void shouldCancelAccountWithZeroBalance() {

        Long accountId = 1L;
        Account account = new Account();

        account.setBalance(BigDecimal.ZERO);

        when(accountRepository.findById(accountId))
                .thenReturn(Optional.of(account));

        accountService.cancel(accountId);

        assertEquals(
                Account.AccountStatus.CANCELLED,
                account.getStatus()
        );

        verify(accountRepository).save(account);
    }
}
