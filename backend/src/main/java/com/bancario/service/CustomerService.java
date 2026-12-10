
package com.bancario.service;

import com.bancario.entity.Customer;
import com.bancario.repository.CustomerRepository;
import com.bancario.repository.AccountRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.Period;
import java.util.List;

@Service
public class CustomerService {

    private final CustomerRepository customerRepository;
    private final AccountRepository accountRepository;

    public CustomerService(
            CustomerRepository customerRepository,
            AccountRepository accountRepository) {
        this.customerRepository = customerRepository;
        this.accountRepository = accountRepository;
    }

    @Transactional
    public Customer create(Customer customer) {
        validateAdult(customer.getBirthDate());

        if (customerRepository.existsByIdentificationNumber(
                customer.getIdentificationNumber())) {
            throw new IllegalArgumentException(
                    "El número de identificación ya está registrado.");
        }

        return customerRepository.save(customer);
    }

    @Transactional(readOnly = true)
    public List<Customer> findAll() {
        return customerRepository.findAll();
    }

    @Transactional(readOnly = true)
    public Customer findById(Long id) {
        return customerRepository.findById(id)
                .orElseThrow(() ->
                        new IllegalArgumentException("Cliente no encontrado."));
    }

    @Transactional
    public Customer update(Long id, Customer updatedCustomer) {
        Customer customer = findById(id);
        validateAdult(updatedCustomer.getBirthDate());

        customerRepository.findByIdentificationNumber(
                updatedCustomer.getIdentificationNumber()
        ).ifPresent(existing -> {
            if (!existing.getId().equals(id)) {
                throw new IllegalArgumentException(
                        "El número de identificación ya pertenece a otro cliente.");
            }
        });

        customer.setIdentificationType(updatedCustomer.getIdentificationType());
        customer.setIdentificationNumber(updatedCustomer.getIdentificationNumber());
        customer.setFirstName(updatedCustomer.getFirstName());
        customer.setLastName(updatedCustomer.getLastName());
        customer.setEmail(updatedCustomer.getEmail());
        customer.setBirthDate(updatedCustomer.getBirthDate());

        return customerRepository.save(customer);
    }

    @Transactional
    public void delete(Long id) {
        Customer customer = findById(id);

        if (accountRepository.existsByCustomer_Id(id)) {
            throw new IllegalStateException(
                    "No se puede eliminar el cliente porque tiene cuentas asociadas.");
        }

        customerRepository.delete(customer);
    }

    private void validateAdult(LocalDate birthDate) {
        if (birthDate == null ||
                Period.between(birthDate, LocalDate.now()).getYears() < 18) {
            throw new IllegalArgumentException(
                    "El cliente debe tener al menos 18 años.");
        }
    }
}
