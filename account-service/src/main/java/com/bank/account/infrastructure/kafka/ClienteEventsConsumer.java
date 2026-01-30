package com.bank.account.infrastructure.kafka;

import com.bank.account.domain.ClientView;
import com.bank.account.infrastructure.ClientViewRepository;
import com.bank.events.ClienteEvent;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class ClienteEventsConsumer {

    private final ClientViewRepository repository;

    @KafkaListener(topics = "${app.kafka.topics.cliente-events}")
    public void onEvent(ClienteEvent event) {
        if (event == null || event.clienteId() == null) {
            return;
        }

        switch (event.eventType()) {
            case "CREATED", "UPDATED" -> upsert(event);
            case "DELETED" -> repository.deleteById(event.clienteId());
            default -> {}
        }
    }

    private void upsert(ClienteEvent e) {
        ClientView view = repository.findById(e.clienteId()).orElseGet(ClientView::new);
        view.setClienteId(e.clienteId());
        view.setNombre(e.nombre() != null ? e.nombre() : view.getNombre());
        view.setEstado(e.estado() != null ? e.estado() : Boolean.TRUE);
        repository.save(view);
    }
}
