package com.bank.account.application.service;

import com.bank.account.application.dto.CuentaCreateRequest;
import com.bank.account.application.dto.CuentaResponse;
import com.bank.account.application.dto.CuentaUpdateRequest;
import com.bank.account.application.mapper.CuentaMapper;
import com.bank.account.domain.ClientView;
import com.bank.account.domain.Cuenta;
import com.bank.account.domain.exceptions.ResourceNotFoundException;
import com.bank.account.infrastructure.ClientViewRepository;
import com.bank.account.infrastructure.CuentaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

@Service
@RequiredArgsConstructor
public class CuentaService {

    private final CuentaRepository cuentaRepository;
    private final ClientViewRepository clientViewRepository;
    private final CuentaMapper mapper;

    @Transactional
    public CuentaResponse create(CuentaCreateRequest request) {
        if (request.getSaldoInicial() == null) {
            throw new IllegalArgumentException("saldo Inicial es requerido");
        }
        if (request.getSaldoInicial().compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("saldo Inicial no puede ser negativo");
        }

        ClientView cliente = clientViewRepository.findById(request.getClienteId())
                .orElseThrow(() -> new ResourceNotFoundException("Cliente no existe en vista local: " + request.getClienteId()));

        Cuenta cuenta = new Cuenta();
        cuenta.setNumeroCuenta(request.getNumeroCuenta());
        cuenta.setTipoCuenta(request.getTipoCuenta());
        cuenta.setSaldoInicial(request.getSaldoInicial());
        cuenta.setSaldoDisponible(request.getSaldoInicial());
        cuenta.setEstado(request.getEstado());
        cuenta.setCliente(cliente);

        try {
            return mapper.toResponse(cuentaRepository.save(cuenta));
        } catch (DataIntegrityViolationException ex) {
            throw ex;
        }
    }

    @Transactional(readOnly = true)
    public CuentaResponse getByNumero(Long numeroCuenta) {
        Cuenta c = cuentaRepository.findById(numeroCuenta)
                .orElseThrow(() -> new ResourceNotFoundException("Cuenta no encontrada: " + numeroCuenta));
        return mapper.toResponse(c);
    }

    @Transactional(readOnly = true)
    public List<CuentaResponse> getByCliente(Long clienteId) {
        return cuentaRepository.findByCliente_ClienteId(clienteId).stream().map(mapper::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public List<CuentaResponse> getAll() {
        return cuentaRepository.findAll().stream().map(mapper::toResponse).toList();
    }

    @Transactional
    public CuentaResponse update(Long numeroCuenta, CuentaUpdateRequest request) {
        Cuenta c = cuentaRepository.findById(numeroCuenta)
                .orElseThrow(() -> new ResourceNotFoundException("Cuenta no encontrada: " + numeroCuenta));

        c.setTipoCuenta(request.getTipoCuenta());
        c.setEstado(request.getEstado());

        return mapper.toResponse(cuentaRepository.save(c));
    }
}
