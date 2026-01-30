package com.bank.customer.application.dto;

import jakarta.validation.constraints.*;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ClienteCreateRequest {

    @NotBlank
    private String nombre;

    @NotBlank
    private String genero;

    @NotNull
    @Min(0)
    private Integer edad;

    @NotBlank
    private String identificacion;

    @NotBlank
    private String direccion;

    @NotBlank
    private String telefono;

    @NotBlank
    private String password;

    private Boolean estado = Boolean.TRUE;
}
