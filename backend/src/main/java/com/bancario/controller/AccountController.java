
package com.bancario.controller;

import com.bancario.entity.Account;
import com.bancario.service.AccountService;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/cuentas")
public class AccountController {

    private final AccountService accountService;

    public AccountController(AccountService accountService) {
        this.accountService = accountService;
    }

    // Crear cuenta
    @PostMapping
    public ResponseEntity<Account> create(
            @RequestParam Account.AccountType type,
            @RequestParam Long customerId,
            @RequestParam(defaultValue = "false") Boolean gmfExempt) {

        Account account = accountService.create(type, customerId, gmfExempt);

        return ResponseEntity.status(HttpStatus.CREATED).body(account);
    }

    // Listar todas las cuentas
    @GetMapping
    public ResponseEntity<List<Account>> findAll() {
        return ResponseEntity.ok(accountService.findAll());
    }

    // Consultar cuenta por ID
    @GetMapping("/{id}")
    public ResponseEntity<Account> findById(@PathVariable Long id) {
        return ResponseEntity.ok(accountService.findById(id));
    }

    // Consultar cuentas de un cliente
    @GetMapping("/cliente/{customerId}")
    public ResponseEntity<List<Account>> findByCustomer(
            @PathVariable Long customerId) {

        return ResponseEntity.ok(accountService.findByCustomer(customerId));
    }

    // Activar cuenta
    @PatchMapping("/{id}/activar")
    public ResponseEntity<Account> activate(@PathVariable Long id) {
        return ResponseEntity.ok(accountService.activate(id));
    }

    // Inactivar cuenta
    @PatchMapping("/{id}/inactivar")
    public ResponseEntity<Account> deactivate(@PathVariable Long id) {
        return ResponseEntity.ok(accountService.deactivate(id));
    }

    // Cancelar cuenta
    @PatchMapping("/{id}/cancelar")
public ResponseEntity<Void> cancel(@PathVariable Long id) {
    accountService.cancel(id);
    return ResponseEntity.noContent().build();
}
}
