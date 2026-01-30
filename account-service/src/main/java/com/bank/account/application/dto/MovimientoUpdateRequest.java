package com.bank.account.application.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDate;

@Getter
@Setter
public class MovimientoUpdateRequest {

    @NotNull
    private LocalDate fecha;

    @NotNull
    private BigDecimal valor;
}
