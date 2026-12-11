
package com.bancario.service;

import com.bancario.entity.Account;
import com.bancario.entity.Customer;
import com.bancario.repository.AccountRepository;
import com.bancario.repository.CustomerRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.security.SecureRandom;
import java.util.List;

@Service
public class AccountService {

    private final AccountRepository accountRepository;
    private final CustomerRepository customerRepository;
    private final SecureRandom random = new SecureRandom();

    public AccountService(
            AccountRepository accountRepository,
            CustomerRepository customerRepository) {
        this.accountRepository = accountRepository;
        this.customerRepository = customerRepository;
    }

    @Transactional
    public Account create(Account.AccountType type, Long customerId,
                          Boolean gmfExempt) {

        Customer customer = customerRepository.findById(customerId)
                .orElseThrow(() ->
                        new IllegalArgumentException("Cliente no encontrado."));

        Account account = new Account();
        account.setAccountType(type);
        account.setCustomer(customer);
        account.setGmfExempt(gmfExempt != null && gmfExempt);
        account.setStatus(Account.AccountStatus.ACTIVE);
        account.setBalance(BigDecimal.ZERO);
        account.setAccountNumber(generateAccountNumber(type));

        return accountRepository.save(account);
    }

    @Transactional(readOnly = true)
    public List<Account> findAll() {
        return accountRepository.findAll();
    }

    @Transactional(readOnly = true)
    public Account findById(Long id) {
        return accountRepository.findById(id)
                .orElseThrow(() ->
                        new IllegalArgumentException("Cuenta no encontrada."));
    }

    @Transactional(readOnly = true)
    public List<Account> findByCustomer(Long customerId) {
        if (!customerRepository.existsById(customerId)) {
            throw new IllegalArgumentException("Cliente no encontrado.");
        }
        return accountRepository.findByCustomer_Id(customerId);
    }

    @Transactional
    public Account activate(Long id) {
        Account account = findById(id);

        if (account.getStatus() == Account.AccountStatus.CANCELLED) {
            throw new IllegalStateException(
                    "No se puede activar una cuenta cancelada.");
        }

        account.setStatus(Account.AccountStatus.ACTIVE);
        return accountRepository.save(account);
    }

    @Transactional
    public Account deactivate(Long id) {
        Account account = findById(id);

        if (account.getStatus() == Account.AccountStatus.CANCELLED) {
            throw new IllegalStateException(
                    "No se puede inactivar una cuenta cancelada.");
        }

        account.setStatus(Account.AccountStatus.INACTIVE);
        return accountRepository.save(account);
    }

    @Transactional
    public void cancel(Long id) {
        Account account = findById(id);

        if (account.getBalance().compareTo(BigDecimal.ZERO) != 0) {
            throw new IllegalStateException(
                    "Solo se pueden cancelar cuentas con saldo cero.");
        }

        account.setStatus(Account.AccountStatus.CANCELLED);
        accountRepository.save(account);
    }

    private String generateAccountNumber(Account.AccountType type) {
        String prefix = type == Account.AccountType.SAVINGS ? "53" : "33";

        for (int attempt = 0; attempt < 100; attempt++) {
            String number = prefix + String.format("%08d",
                    random.nextInt(100_000_000));

            if (!accountRepository.existsByAccountNumber(number)) {
                return number;
            }
        }

        throw new IllegalStateException(
                "No fue posible generar un número de cuenta disponible.");
    }
}
