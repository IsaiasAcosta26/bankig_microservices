package com.bank.account.application.service;

import com.bank.account.application.dto.MovimientoCreateRequest;
import com.bank.account.application.dto.MovimientoResponse;
import com.bank.account.application.dto.MovimientoUpdateRequest;
import com.bank.account.application.mapper.MovimientoMapper;
import com.bank.account.domain.Cuenta;
import com.bank.account.domain.Movimiento;
import com.bank.account.domain.TipoMovimiento;
import com.bank.account.domain.exceptions.InsufficientFundsException;
import com.bank.account.domain.exceptions.ResourceNotFoundException;
import com.bank.account.infrastructure.CuentaRepository;
import com.bank.account.infrastructure.MovimientoRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

@Service
@RequiredArgsConstructor
public class MovimientoService {

    private final CuentaRepository cuentaRepository;
    private final MovimientoRepository movimientoRepository;
    private final MovimientoMapper mapper;

    @Transactional
    public MovimientoResponse create(MovimientoCreateRequest request) {
        if (request.getValor() == null) {
            throw new IllegalArgumentException("valor es requerido");
        }
        if (request.getValor().compareTo(BigDecimal.ZERO) == 0) {
            throw new IllegalArgumentException("valor no puede ser 0");
        }

        Cuenta cuenta = cuentaRepository.findById(request.getNumeroCuenta())
                .orElseThrow(() -> new ResourceNotFoundException("Cuenta no encontrada: " + request.getNumeroCuenta()));

        BigDecimal nuevoSaldo = cuenta.getSaldoDisponible().add(request.getValor());
        if (nuevoSaldo.compareTo(BigDecimal.ZERO) < 0) {
            throw new InsufficientFundsException("Saldo no disponible");
        }

        Movimiento m = new Movimiento();
        m.setCuenta(cuenta);
        m.setFecha(request.getFecha());
        m.setValor(request.getValor());
        m.setTipoMovimiento(request.getValor().compareTo(BigDecimal.ZERO) >= 0 ? TipoMovimiento.DEPOSITO : TipoMovimiento.RETIRO);
        m.setSaldo(nuevoSaldo);

        cuenta.setSaldoDisponible(nuevoSaldo);
        cuentaRepository.save(cuenta);

        return mapper.toResponse(movimientoRepository.save(m));
    }

    @Transactional(readOnly = true)
    public MovimientoResponse getById(Long id) {
        Movimiento m = movimientoRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Movimiento no encontrado: " + id));
        return mapper.toResponse(m);
    }

    @Transactional(readOnly = true)
    public List<MovimientoResponse> getByCuenta(Long numeroCuenta) {
        return movimientoRepository.findByCuenta_NumeroCuentaOrderByFechaAscMovimientoIdAsc(numeroCuenta)
                .stream().map(mapper::toResponse).toList();
    }

    @Transactional
    public MovimientoResponse update(Long movimientoId, MovimientoUpdateRequest request) {
        if (request.getValor() == null) {
            throw new IllegalArgumentException("valor es requerido");
        }
        if (request.getValor().compareTo(BigDecimal.ZERO) == 0) {
            throw new IllegalArgumentException("valor no puede ser 0");
        }

        Movimiento m = movimientoRepository.findById(movimientoId)
                .orElseThrow(() -> new ResourceNotFoundException("Movimiento no encontrado: " + movimientoId));

        m.setFecha(request.getFecha());
        m.setValor(request.getValor());
        m.setTipoMovimiento(request.getValor().compareTo(BigDecimal.ZERO) >= 0 ? TipoMovimiento.DEPOSITO : TipoMovimiento.RETIRO);

        movimientoRepository.save(m);

        recalculateCuenta(m.getCuenta().getNumeroCuenta());

        Movimiento reloaded = movimientoRepository.findById(movimientoId)
                .orElseThrow(() -> new ResourceNotFoundException("Movimiento no encontrado: " + movimientoId));

        return mapper.toResponse(reloaded);
    }

    private void recalculateCuenta(Long numeroCuenta) {
        Cuenta cuenta = cuentaRepository.findById(numeroCuenta)
                .orElseThrow(() -> new ResourceNotFoundException("Cuenta no encontrada: " + numeroCuenta));

        BigDecimal saldo = cuenta.getSaldoInicial();
        List<Movimiento> movimientos = movimientoRepository.findByCuenta_NumeroCuentaOrderByFechaAscMovimientoIdAsc(numeroCuenta);

        for (Movimiento mov : movimientos) {
            saldo = saldo.add(mov.getValor());
            if (saldo.compareTo(BigDecimal.ZERO) < 0) {
                throw new InsufficientFundsException("Saldo no disponible");
            }
            mov.setSaldo(saldo);
        }

        cuenta.setSaldoDisponible(saldo);
        cuentaRepository.save(cuenta);
        movimientoRepository.saveAll(movimientos);
    }
}
