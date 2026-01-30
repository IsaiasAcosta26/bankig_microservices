package com.bank.customer.application.dto;

import lombok.Builder;

@Builder
public record ClienteResponse(
        Long clienteId,
        String nombre,
        String genero,
        Integer edad,
        String identificacion,
        String direccion,
        String telefono,
        Boolean estado
) {}
