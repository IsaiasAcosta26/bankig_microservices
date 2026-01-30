package com.bank.account.application.dto;

import com.bank.account.domain.TipoCuenta;
import lombok.Builder;

import java.math.BigDecimal;

@Builder
public record CuentaResponse(
        Long numeroCuenta,
        TipoCuenta tipoCuenta,
        BigDecimal saldoInicial,
        BigDecimal saldoDisponible,
        Boolean estado,
        Long clienteId
) {}
