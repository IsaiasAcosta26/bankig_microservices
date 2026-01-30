package com.bank.events;

import java.time.Instant;

/**
 * Evento de dominio publicado por customer-service.
 * account-service lo consume para mantener una vista local (client_view) y evitar llamadas HTTP.
 */
public record ClienteEvent(
        String eventType,
        Long clienteId,
        String nombre,
        String genero,
        Integer edad,
        String identificacion,
        String direccion,
        String telefono,
        Boolean estado,
        Instant occurredAt
) {}
