package com.bank.account.application.dto;

import com.bank.account.domain.TipoCuenta;
import lombok.Builder;

import java.math.BigDecimal;
import java.time.LocalDate;

@Builder
public record ReporteEstadoCuentaItem(
        LocalDate fecha,
        String cliente,
        Long numeroCuenta,
        TipoCuenta tipo,
        BigDecimal saldoInicial,
        Boolean estado,
        BigDecimal movimiento,
        BigDecimal saldoDisponible
) {}
