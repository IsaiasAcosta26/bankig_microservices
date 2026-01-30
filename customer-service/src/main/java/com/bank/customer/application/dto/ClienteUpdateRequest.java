package com.bank.customer.application.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ClienteUpdateRequest {

    @NotBlank
    private String nombre;

    @NotBlank
    private String genero;

    @NotNull
    @Min(0)
    private Integer edad;

    @NotBlank
    private String direccion;

    @NotBlank
    private String telefono;

    private Boolean estado = Boolean.TRUE;
}
