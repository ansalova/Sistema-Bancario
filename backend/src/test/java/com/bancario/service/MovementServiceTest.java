
package com.bancario.service;

import com.bancario.entity.Account;
import com.bancario.entity.Movement;

import com.bancario.repository.AccountRepository;
import com.bancario.repository.MovementRepository;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class MovementServiceTest {

    @Mock
    private MovementRepository movementRepository;

    @Mock
    private AccountRepository accountRepository;

    @InjectMocks
    private MovementService movementService;

    // PRUEBA 1: Consultar movimientos de una cuenta existente
    @Test
    void shouldFindMovementsByAccount() {

        Long accountId = 1L;

        Account account = new Account();
        Movement movement = new Movement();

        List<Movement> movements = List.of(movement);

        when(accountRepository.findById(accountId))
                .thenReturn(Optional.of(account));

        when(movementRepository
                .findByAccount_IdOrderByMovementDateDesc(accountId))
                .thenReturn(movements);

        List<Movement> result =
                movementService.findByAccount(accountId);

        assertNotNull(result);
        assertEquals(1, result.size());
        assertSame(movements, result);

        verify(accountRepository).findById(accountId);

        verify(movementRepository)
                .findByAccount_IdOrderByMovementDateDesc(accountId);
    }

    // PRUEBA 2: Rechazar consulta de una cuenta inexistente
    @Test
    void shouldThrowExceptionWhenAccountDoesNotExist() {

        Long accountId = 99L;

        when(accountRepository.findById(accountId))
                .thenReturn(Optional.empty());

        assertThrows(IllegalArgumentException.class,
                () -> movementService.findByAccount(accountId));

        verify(accountRepository).findById(accountId);

        verifyNoInteractions(movementRepository);
    }

    // PRUEBA 3: Consultar una cuenta sin movimientos
    @Test
    void shouldReturnEmptyListWhenAccountHasNoMovements() {

        Long accountId = 1L;

        Account account = new Account();

        when(accountRepository.findById(accountId))
                .thenReturn(Optional.of(account));

        when(movementRepository
                .findByAccount_IdOrderByMovementDateDesc(accountId))
                .thenReturn(List.of());

        List<Movement> result =
                movementService.findByAccount(accountId);

        assertNotNull(result);
        assertTrue(result.isEmpty());

        verify(movementRepository)
                .findByAccount_IdOrderByMovementDateDesc(accountId);
    }
}
