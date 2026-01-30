package com.bank.account.web.controller;

import com.bank.account.application.dto.CuentaCreateRequest;
import com.bank.account.application.dto.CuentaResponse;
import com.bank.account.application.dto.CuentaUpdateRequest;
import com.bank.account.application.service.CuentaService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/cuentas")
@RequiredArgsConstructor
public class CuentaController {

    private final CuentaService service;

    @PostMapping
    public ResponseEntity<CuentaResponse> create(@Valid @RequestBody CuentaCreateRequest request) {
        return ResponseEntity.ok(service.create(request));
    }

    @GetMapping("/{numeroCuenta}")
    public ResponseEntity<CuentaResponse> get(@PathVariable("numeroCuenta") Long numeroCuenta) {
        return ResponseEntity.ok(service.getByNumero(numeroCuenta));
    }

    /**
     * Si viene ?cliente=..., filtra por cliente.
     * Si no viene, lista todas las cuentas.
     */
    @GetMapping
    public ResponseEntity<List<CuentaResponse>> list(@RequestParam(value = "cliente", required = false) Long clienteId) {
        return (clienteId == null)
                ? ResponseEntity.ok(service.getAll())
                : ResponseEntity.ok(service.getByCliente(clienteId));
    }

    @PutMapping("/{numeroCuenta}")
    public ResponseEntity<CuentaResponse> update(@PathVariable("numeroCuenta") Long numeroCuenta,
                                                 @Valid @RequestBody CuentaUpdateRequest request) {
        return ResponseEntity.ok(service.update(numeroCuenta, request));
    }
}
