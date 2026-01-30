package com.bank.account.web.controller;

import com.bank.account.application.dto.ReporteEstadoCuentaItem;
import com.bank.account.application.service.ReporteService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/reportes")
@RequiredArgsConstructor
public class ReporteController {

    private final ReporteService service;

    @GetMapping
    public ResponseEntity<List<ReporteEstadoCuentaItem>> estadoCuenta(
            @RequestParam("cliente") Long clienteId,
            @RequestParam("fecha") String rango) {

        String[] parts = (rango == null) ? new String[0] : rango.split(",");
        if (parts.length != 2) {
            throw new IllegalArgumentException("Parámetro fecha inválido. Use formato: YYYY-MM-DD,YYYY-MM-DD");
        }

        LocalDate from = LocalDate.parse(parts[0].trim());
        LocalDate to = LocalDate.parse(parts[1].trim());

        if (to.isBefore(from)) {
            throw new IllegalArgumentException("Rango de fechas inválido: la fecha final no puede ser menor que la inicial");
        }

        return ResponseEntity.ok(service.estadoCuenta(clienteId, from, to));
    }
}
