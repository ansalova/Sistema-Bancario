
package com.bancario.controller;

import com.bancario.entity.Movement;
import com.bancario.service.MovementService;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/cuentas")
public class MovementController {

    private final MovementService movementService;

    public MovementController(MovementService movementService) {
        this.movementService = movementService;
    }

    // Consultar movimientos de una cuenta
    @GetMapping("/{accountId}/movimientos")
    public ResponseEntity<List<Movement>> findMovements(
            @PathVariable Long accountId) {

        return ResponseEntity.ok(
                movementService.findByAccount(accountId));
    }

    // Consultar extracto bancario de una cuenta
    @GetMapping("/{accountId}/extracto")
    public ResponseEntity<List<Movement>> findStatement(
            @PathVariable Long accountId) {

        return ResponseEntity.ok(
                movementService.findByAccount(accountId));
    }
}
