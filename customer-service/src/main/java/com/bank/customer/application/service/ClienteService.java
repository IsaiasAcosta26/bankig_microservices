package com.bank.customer.application.service;

import com.bank.customer.application.dto.ClienteCreateRequest;
import com.bank.customer.application.dto.ClienteResponse;
import com.bank.customer.application.dto.ClienteUpdateRequest;
import com.bank.customer.application.events.ClienteEventPublisher;
import com.bank.customer.application.mapper.ClienteMapper;
import com.bank.customer.domain.Cliente;
import com.bank.customer.domain.exceptions.ResourceNotFoundException;
import com.bank.customer.infrastructure.ClienteRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ClienteService {

    private final ClienteRepository repository;
    private final ClienteMapper mapper;
    private final ClienteEventPublisher publisher;
    private final org.springframework.security.crypto.password.PasswordEncoder passwordEncoder;

    @org.springframework.transaction.annotation.Transactional
    public ClienteResponse create(ClienteCreateRequest request) {
        if (repository.existsByIdentificacion(request.getIdentificacion())) {
            throw new com.bank.customer.domain.exceptions.DomainException(
                    "Identificación ya existe: " + request.getIdentificacion()
            );
        }

        Cliente entity = mapper.toEntity(request);
        entity.setPassword(passwordEncoder.encode(request.getPassword()));

        Cliente saved = repository.save(entity);
        publishAfterCommit(() -> publisher.publishCreated(saved));
        return mapper.toResponse(saved);
    }

    @org.springframework.transaction.annotation.Transactional(readOnly = true)
    public ClienteResponse getById(Long id) {
        Cliente c = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Cliente no encontrado: " + id));
        return mapper.toResponse(c);
    }

    @org.springframework.transaction.annotation.Transactional(readOnly = true)
    public List<ClienteResponse> getAll() {
        return repository.findAll().stream().map(mapper::toResponse).toList();
    }

    @org.springframework.transaction.annotation.Transactional
    public ClienteResponse update(Long id, ClienteUpdateRequest request) {
        Cliente c = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Cliente no encontrado: " + id));

        mapper.updateEntity(request, c);
        Cliente saved = repository.save(c);

        publishAfterCommit(() -> publisher.publishUpdated(saved));
        return mapper.toResponse(saved);
    }

    @org.springframework.transaction.annotation.Transactional
    public void delete(Long id) {
        if (!repository.existsById(id)) {
            throw new ResourceNotFoundException("Cliente no encontrado: " + id);
        }
        repository.deleteById(id);
        publishAfterCommit(() -> publisher.publishDeleted(id));
    }

    private static void publishAfterCommit(Runnable action) {
        if (!org.springframework.transaction.support.TransactionSynchronizationManager.isSynchronizationActive()) {
            action.run();
            return;
        }
        org.springframework.transaction.support.TransactionSynchronizationManager.registerSynchronization(
                new org.springframework.transaction.support.TransactionSynchronization() {
                    @Override public void afterCommit() { action.run(); }
                }
        );
    }
}
