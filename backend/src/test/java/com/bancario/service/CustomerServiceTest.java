
package com.bancario.service;

import com.bancario.entity.Customer;
import com.bancario.repository.AccountRepository;
import com.bancario.repository.CustomerRepository;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CustomerServiceTest {

    @Mock
    private CustomerRepository customerRepository;

    @Mock
    private AccountRepository accountRepository;

    @InjectMocks
    private CustomerService customerService;

    // Crear un cliente válido para reutilizarlo
    private Customer createValidCustomer() {
        Customer customer = new Customer();

        customer.setIdentificationType("CC");
        customer.setIdentificationNumber("1000000001");
        customer.setFirstName("Carlos");
        customer.setLastName("Ramirez");
        customer.setEmail("carlos@gmail.com");
        customer.setBirthDate(LocalDate.now().minusYears(30));

        return customer;
    }

    // PRUEBA 1: Crear cliente correctamente
    @Test
    void shouldCreateCustomerSuccessfully() {

        Customer customer = createValidCustomer();

        when(customerRepository.existsByIdentificationNumber(
                customer.getIdentificationNumber()))
                .thenReturn(false);

        when(customerRepository.save(customer))
                .thenReturn(customer);

        Customer result = customerService.create(customer);

        assertNotNull(result);
        assertEquals("Carlos", result.getFirstName());

        verify(customerRepository).save(customer);
    }

    // PRUEBA 2: Rechazar clientes menores de edad
    @Test
    void shouldNotCreateMinorCustomer() {

        Customer customer = createValidCustomer();

        customer.setBirthDate(LocalDate.now().minusYears(17));

        assertThrows(IllegalArgumentException.class,
                () -> customerService.create(customer));

        verifyNoInteractions(customerRepository, accountRepository);
    }

    // PRUEBA 3: Rechazar identificaciones duplicadas
    @Test
    void shouldNotCreateDuplicateCustomer() {

        Customer customer = createValidCustomer();

        when(customerRepository.existsByIdentificationNumber(
                customer.getIdentificationNumber()))
                .thenReturn(true);

        assertThrows(IllegalArgumentException.class,
                () -> customerService.create(customer));

        verify(customerRepository, never()).save(any(Customer.class));
    }

    // PRUEBA 4: No eliminar clientes con cuentas asociadas
    @Test
    void shouldNotDeleteCustomerWithAccounts() {

        Long customerId = 1L;
        Customer customer = createValidCustomer();

        when(customerRepository.findById(customerId))
                .thenReturn(Optional.of(customer));

        when(accountRepository.existsByCustomer_Id(customerId))
                .thenReturn(true);

        assertThrows(IllegalStateException.class,
                () -> customerService.delete(customerId));

        verify(customerRepository, never()).delete(any(Customer.class));
    }

    // PRUEBA 5: Eliminar clientes sin cuentas asociadas
    @Test
    void shouldDeleteCustomerWithoutAccounts() {

        Long customerId = 1L;
        Customer customer = createValidCustomer();

        when(customerRepository.findById(customerId))
                .thenReturn(Optional.of(customer));

        when(accountRepository.existsByCustomer_Id(customerId))
                .thenReturn(false);

        customerService.delete(customerId);

        verify(customerRepository).delete(customer);
    }
}
