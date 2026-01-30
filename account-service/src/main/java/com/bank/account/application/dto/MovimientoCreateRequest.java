package com.bank.account.application.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.DecimalMin;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDate;

@Getter
@Setter
public class MovimientoCreateRequest {

    @NotNull
    private Long numeroCuenta;

    @NotNull
    private LocalDate fecha;

    @NotNull
    @DecimalMin(value = "0.01", inclusive = false, message = "valor debe ser diferente de 0")
    private BigDecimal valor;
}
