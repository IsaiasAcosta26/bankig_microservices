package com.bank.account.application.dto;

import com.bank.account.domain.TipoCuenta;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class CuentaUpdateRequest {

    @NotNull
    private TipoCuenta tipoCuenta;

    @NotNull
    private Boolean estado;
}
