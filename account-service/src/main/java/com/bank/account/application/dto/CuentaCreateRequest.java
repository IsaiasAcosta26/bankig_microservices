package com.bank.account.application.dto;

import com.bank.account.domain.TipoCuenta;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

@Getter
@Setter
public class CuentaCreateRequest {

    @NotNull
    private Long numeroCuenta;

    @NotNull
    private TipoCuenta tipoCuenta;

    @NotNull
    @PositiveOrZero
    private BigDecimal saldoInicial;

    @NotNull
    private Boolean estado;

    @NotNull
    private Long clienteId;
}
