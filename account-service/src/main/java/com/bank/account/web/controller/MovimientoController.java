package com.bank.account.web.controller;

import com.bank.account.application.dto.MovimientoCreateRequest;
import com.bank.account.application.dto.MovimientoResponse;
import com.bank.account.application.dto.MovimientoUpdateRequest;
import com.bank.account.application.service.MovimientoService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/movimientos")
@RequiredArgsConstructor
public class MovimientoController {

    private final MovimientoService service;

    @PostMapping
    public ResponseEntity<MovimientoResponse> create(@Valid @RequestBody MovimientoCreateRequest request) {
        return ResponseEntity.ok(service.create(request));
    }

    @GetMapping("/{id}")
    public ResponseEntity<MovimientoResponse> get(@PathVariable Long id) {
        return ResponseEntity.ok(service.getById(id));
    }

    @GetMapping
    public ResponseEntity<List<MovimientoResponse>> byCuenta(@RequestParam("cuenta") Long numeroCuenta) {
        return ResponseEntity.ok(service.getByCuenta(numeroCuenta));
    }

    @PutMapping("/{id}")
    public ResponseEntity<MovimientoResponse> update(@PathVariable Long id,
                                                     @Valid @RequestBody MovimientoUpdateRequest request) {
        return ResponseEntity.ok(service.update(id, request));
    }
}
