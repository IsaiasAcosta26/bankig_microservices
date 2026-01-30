package com.bank.customer.application.events;

import com.bank.events.ClienteEvent;
import com.bank.customer.domain.Cliente;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

import java.time.Instant;

@Component
@RequiredArgsConstructor
public class ClienteEventPublisher {

    private final KafkaTemplate<String, ClienteEvent> kafkaTemplate;

    @Value("${app.kafka.topics.cliente-events}")
    private String topic;

    public void publishCreated(Cliente c) {
        kafkaTemplate.send(topic, c.getClienteId().toString(), toEvent("CREATED", c));
    }

    public void publishUpdated(Cliente c) {
        kafkaTemplate.send(topic, c.getClienteId().toString(), toEvent("UPDATED", c));
    }

    public void publishDeleted(Long clienteId) {
        ClienteEvent event = new ClienteEvent(
                "DELETED",
                clienteId,
                null, null, null, null, null, null,
                null,
                Instant.now()
        );
        kafkaTemplate.send(topic, clienteId.toString(), event);
    }

    private static ClienteEvent toEvent(String type, Cliente c) {
        return new ClienteEvent(
                type,
                c.getClienteId(),
                c.getNombre(),
                c.getGenero(),
                c.getEdad(),
                c.getIdentificacion(),
                c.getDireccion(),
                c.getTelefono(),
                c.getEstado(),
                Instant.now()
        );
    }
}
