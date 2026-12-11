
package com.bancario.service;

import com.bancario.entity.Movement;
import com.bancario.repository.AccountRepository;
import com.bancario.repository.MovementRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional(readOnly = true)
public class MovementService {

    private final MovementRepository movementRepository;
    private final AccountRepository accountRepository;

    public MovementService(
            MovementRepository movementRepository,
            AccountRepository accountRepository) {
        this.movementRepository = movementRepository;
        this.accountRepository = accountRepository;
    }

    // Consultar movimientos y extracto de una cuenta
    public List<Movement> findByAccount(Long accountId) {

        accountRepository.findById(accountId)
                .orElseThrow(() ->
                        new IllegalArgumentException("La cuenta no existe"));

        return movementRepository
                .findByAccount_IdOrderByMovementDateDesc(accountId);
    }
}
