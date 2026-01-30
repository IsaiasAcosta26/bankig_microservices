package com.bank.account.application.dto;

import com.bank.account.domain.TipoMovimiento;
import lombok.Builder;

import java.math.BigDecimal;
import java.time.LocalDate;

@Builder
public record MovimientoResponse(
        Long movimientoId,
        LocalDate fecha,
        TipoMovimiento tipoMovimiento,
        BigDecimal valor,
        BigDecimal saldo,
        Long numeroCuenta
) {}
