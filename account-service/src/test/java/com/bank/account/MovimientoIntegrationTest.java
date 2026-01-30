package com.bank.account;

import com.bank.account.application.dto.MovimientoCreateRequest;
import com.bank.account.application.dto.MovimientoResponse;
import com.bank.account.application.dto.MovimientoUpdateRequest;
import com.bank.account.application.mapper.MovimientoMapper;
import com.bank.account.application.service.MovimientoService;
import com.bank.account.domain.*;
import com.bank.account.domain.exceptions.InsufficientFundsException;
import com.bank.account.domain.exceptions.ResourceNotFoundException;
import com.bank.account.infrastructure.CuentaRepository;
import com.bank.account.infrastructure.MovimientoRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.Mockito.*;

@ExtendWith(org.mockito.junit.jupiter.MockitoExtension.class)
class MovimientoServiceTest {

    @Mock private CuentaRepository cuentaRepository;
    @Mock private MovimientoRepository movimientoRepository;
    @Mock private MovimientoMapper mapper;

    @InjectMocks private MovimientoService service;

    private Cuenta cuentaBase(Long numeroCuenta, BigDecimal saldoInicial, BigDecimal saldoDisponible) {
        ClientView cliente = new ClientView();
        cliente.setClienteId(1L);
        cliente.setNombre("Nuevo Cliente");
        cliente.setEstado(true);

        Cuenta cuenta = new Cuenta();
        cuenta.setNumeroCuenta(numeroCuenta);
        cuenta.setTipoCuenta(TipoCuenta.AHORROS);
        cuenta.setSaldoInicial(saldoInicial);
        cuenta.setSaldoDisponible(saldoDisponible);
        cuenta.setEstado(true);
        cuenta.setCliente(cliente);
        return cuenta;
    }

    @Test
    void create_shouldThrow_whenValorNull() {
        MovimientoCreateRequest req = new MovimientoCreateRequest();
        req.setNumeroCuenta(999999L);
        req.setFecha(LocalDate.of(2022, 2, 10));
        req.setValor(null);

        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> service.create(req));
        assertEquals("valor es requerido", ex.getMessage());

        verifyNoInteractions(cuentaRepository, movimientoRepository, mapper);
    }

    @Test
    void create_shouldThrow_whenValorZero() {
        MovimientoCreateRequest req = new MovimientoCreateRequest();
        req.setNumeroCuenta(999999L);
        req.setFecha(LocalDate.of(2022, 2, 10));
        req.setValor(BigDecimal.ZERO);

        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> service.create(req));
        assertEquals("valor no puede ser 0", ex.getMessage());

        verifyNoInteractions(cuentaRepository, movimientoRepository, mapper);
    }

    @Test
    void create_shouldThrow_whenCuentaNotFound() {
        MovimientoCreateRequest req = new MovimientoCreateRequest();
        req.setNumeroCuenta(999999L);
        req.setFecha(LocalDate.of(2022, 2, 10));
        req.setValor(new BigDecimal("50.00"));

        when(cuentaRepository.findById(999999L)).thenReturn(Optional.empty());

        ResourceNotFoundException ex = assertThrows(ResourceNotFoundException.class, () -> service.create(req));
        assertEquals("Cuenta no encontrada: 999999", ex.getMessage());

        verify(cuentaRepository).findById(999999L);
        verifyNoMoreInteractions(cuentaRepository);
        verifyNoInteractions(movimientoRepository, mapper);
    }

    @Test
    void create_shouldThrow_whenInsufficientFunds() {
        Long numeroCuenta = 888888L;
        Cuenta cuenta = cuentaBase(numeroCuenta, new BigDecimal("100.00"), new BigDecimal("10.00"));

        MovimientoCreateRequest req = new MovimientoCreateRequest();
        req.setNumeroCuenta(numeroCuenta);
        req.setFecha(LocalDate.of(2022, 2, 10));
        req.setValor(new BigDecimal("-50.00"));

        when(cuentaRepository.findById(numeroCuenta)).thenReturn(Optional.of(cuenta));

        InsufficientFundsException ex = assertThrows(InsufficientFundsException.class, () -> service.create(req));
        assertEquals("Saldo no disponible", ex.getMessage());

        verify(cuentaRepository).findById(numeroCuenta);
        verify(cuentaRepository, never()).save(any(Cuenta.class));
        verifyNoInteractions(movimientoRepository, mapper);
    }

    @Test
    void create_shouldPersistMovimientoAndUpdateSaldo_whenDeposito() {
        Long numeroCuenta = 999999L;
        Cuenta cuenta = cuentaBase(numeroCuenta, new BigDecimal("2000.00"), new BigDecimal("2000.00"));

        MovimientoCreateRequest req = new MovimientoCreateRequest();
        req.setNumeroCuenta(numeroCuenta);
        req.setFecha(LocalDate.of(2022, 2, 10));
        req.setValor(new BigDecimal("600.00"));

        when(cuentaRepository.findById(numeroCuenta)).thenReturn(Optional.of(cuenta));
        when(cuentaRepository.save(any(Cuenta.class))).thenAnswer(inv -> inv.getArgument(0));

        // capturar el movimiento que se persiste
        ArgumentCaptor<Movimiento> movCaptor = ArgumentCaptor.forClass(Movimiento.class);
        when(movimientoRepository.save(movCaptor.capture())).thenAnswer(inv -> inv.getArgument(0));

        MovimientoResponse expected = MovimientoResponse.builder()
                .movimientoId(1L)
                .fecha(req.getFecha())
                .tipoMovimiento(TipoMovimiento.DEPOSITO)
                .valor(req.getValor())
                .saldo(new BigDecimal("2600.00"))
                .numeroCuenta(numeroCuenta)
                .build();

        when(mapper.toResponse(any(Movimiento.class))).thenReturn(expected);

        MovimientoResponse resp = service.create(req);

        assertNotNull(resp);
        assertEquals(new BigDecimal("2600.00"), resp.saldo());
        assertEquals(TipoMovimiento.DEPOSITO, resp.tipoMovimiento());

        // verificaciones clave de dominio/persistencia
        assertEquals(new BigDecimal("2600.00"), cuenta.getSaldoDisponible(), "Debe actualizar saldoDisponible en Cuenta");

        Movimiento persisted = movCaptor.getValue();
        assertEquals(numeroCuenta, persisted.getCuenta().getNumeroCuenta());
        assertEquals(req.getFecha(), persisted.getFecha());
        assertEquals(req.getValor(), persisted.getValor());
        assertEquals(TipoMovimiento.DEPOSITO, persisted.getTipoMovimiento());
        assertEquals(new BigDecimal("2600.00"), persisted.getSaldo());

        verify(cuentaRepository).findById(numeroCuenta);
        verify(cuentaRepository).save(any(Cuenta.class));
        verify(movimientoRepository).save(any(Movimiento.class));
        verify(mapper).toResponse(any(Movimiento.class));
    }

    @Test
    void create_shouldPersistMovimientoAndUpdateSaldo_whenRetiro() {
        Long numeroCuenta = 777777L;
        Cuenta cuenta = cuentaBase(numeroCuenta, new BigDecimal("100.00"), new BigDecimal("100.00"));

        MovimientoCreateRequest req = new MovimientoCreateRequest();
        req.setNumeroCuenta(numeroCuenta);
        req.setFecha(LocalDate.of(2022, 2, 11));
        req.setValor(new BigDecimal("-50.00"));

        when(cuentaRepository.findById(numeroCuenta)).thenReturn(Optional.of(cuenta));
        when(cuentaRepository.save(any(Cuenta.class))).thenAnswer(inv -> inv.getArgument(0));

        ArgumentCaptor<Movimiento> movCaptor = ArgumentCaptor.forClass(Movimiento.class);
        when(movimientoRepository.save(movCaptor.capture())).thenAnswer(inv -> inv.getArgument(0));

        MovimientoResponse expected = MovimientoResponse.builder()
                .movimientoId(1L)
                .fecha(req.getFecha())
                .tipoMovimiento(TipoMovimiento.RETIRO)
                .valor(req.getValor())
                .saldo(new BigDecimal("50.00"))
                .numeroCuenta(numeroCuenta)
                .build();

        when(mapper.toResponse(any(Movimiento.class))).thenReturn(expected);

        MovimientoResponse resp = service.create(req);

        assertEquals(new BigDecimal("50.00"), resp.saldo());
        assertEquals(TipoMovimiento.RETIRO, resp.tipoMovimiento());
        assertEquals(new BigDecimal("50.00"), cuenta.getSaldoDisponible());

        Movimiento persisted = movCaptor.getValue();
        assertEquals(TipoMovimiento.RETIRO, persisted.getTipoMovimiento());
        assertEquals(new BigDecimal("50.00"), persisted.getSaldo());
    }

    @Test
    void getById_shouldThrow_whenMovimientoNotFound() {
        when(movimientoRepository.findById(99L)).thenReturn(Optional.empty());

        ResourceNotFoundException ex = assertThrows(ResourceNotFoundException.class, () -> service.getById(99L));
        assertEquals("Movimiento no encontrado: 99", ex.getMessage());

        verify(movimientoRepository).findById(99L);
        verifyNoInteractions(mapper);
    }

    @Test
    void update_shouldRecalculateSaldo_andReturnMappedResponse() {
        Long numeroCuenta = 999999L;
        Long movimientoId = 10L;

        Cuenta cuenta = cuentaBase(numeroCuenta, new BigDecimal("100.00"), new BigDecimal("100.00"));

        Movimiento movimientoExistente = new Movimiento();
        movimientoExistente.setMovimientoId(movimientoId);
        movimientoExistente.setCuenta(cuenta);
        movimientoExistente.setFecha(LocalDate.of(2022, 2, 10));
        movimientoExistente.setValor(new BigDecimal("50.00"));
        movimientoExistente.setTipoMovimiento(TipoMovimiento.DEPOSITO);
        movimientoExistente.setSaldo(new BigDecimal("150.00"));

        MovimientoUpdateRequest updateReq = new MovimientoUpdateRequest();
        updateReq.setFecha(LocalDate.of(2022, 2, 12));
        updateReq.setValor(new BigDecimal("30.00"));

        // findById en update() se llama 2 veces (antes y después del recálculo)
        when(movimientoRepository.findById(movimientoId))
                .thenReturn(Optional.of(movimientoExistente))   // primera vez
                .thenReturn(Optional.of(movimientoExistente));  // segunda vez

        when(movimientoRepository.save(any(Movimiento.class))).thenAnswer(inv -> inv.getArgument(0));

        // recalculateCuenta() dependencies
        when(cuentaRepository.findById(numeroCuenta)).thenReturn(Optional.of(cuenta));

        Movimiento m1 = new Movimiento();
        m1.setMovimientoId(1L);
        m1.setCuenta(cuenta);
        m1.setFecha(LocalDate.of(2022, 2, 12));
        m1.setValor(new BigDecimal("30.00")); // ya actualizado
        m1.setTipoMovimiento(TipoMovimiento.DEPOSITO);

        when(movimientoRepository.findByCuenta_NumeroCuentaOrderByFechaAscMovimientoIdAsc(numeroCuenta))
                .thenReturn(List.of(m1));

        when(cuentaRepository.save(any(Cuenta.class))).thenAnswer(inv -> inv.getArgument(0));
        when(movimientoRepository.saveAll(anyList())).thenAnswer(inv -> inv.getArgument(0));

        MovimientoResponse expected = MovimientoResponse.builder()
                .movimientoId(movimientoId)
                .fecha(updateReq.getFecha())
                .tipoMovimiento(TipoMovimiento.DEPOSITO)
                .valor(updateReq.getValor())
                .saldo(new BigDecimal("130.00")) // 100 + 30
                .numeroCuenta(numeroCuenta)
                .build();

        when(mapper.toResponse(any(Movimiento.class))).thenReturn(expected);

        MovimientoResponse resp = service.update(movimientoId, updateReq);

        assertNotNull(resp);
        assertEquals(new BigDecimal("130.00"), resp.saldo());
        assertEquals(TipoMovimiento.DEPOSITO, resp.tipoMovimiento());

        // Verifica que recalculate actualizó saldoDisponible final
        assertEquals(new BigDecimal("130.00"), cuenta.getSaldoDisponible());

        verify(movimientoRepository, times(2)).findById(movimientoId);
        verify(movimientoRepository).save(any(Movimiento.class));
        verify(cuentaRepository).findById(numeroCuenta);
        verify(movimientoRepository).findByCuenta_NumeroCuentaOrderByFechaAscMovimientoIdAsc(numeroCuenta);
        verify(cuentaRepository).save(any(Cuenta.class));
        verify(movimientoRepository).saveAll(anyList());
        verify(mapper).toResponse(any(Movimiento.class));
    }

    @Test
    void update_shouldThrow_whenRecalculateGoesNegative() {
        Long numeroCuenta = 555555L;
        Long movimientoId = 77L;

        Cuenta cuenta = cuentaBase(numeroCuenta, new BigDecimal("100.00"), new BigDecimal("100.00"));

        Movimiento movimientoExistente = new Movimiento();
        movimientoExistente.setMovimientoId(movimientoId);
        movimientoExistente.setCuenta(cuenta);

        MovimientoUpdateRequest updateReq = new MovimientoUpdateRequest();
        updateReq.setFecha(LocalDate.of(2022, 2, 12));
        updateReq.setValor(new BigDecimal("-200.00")); // provoca saldo negativo al recalcular

        when(movimientoRepository.findById(movimientoId)).thenReturn(Optional.of(movimientoExistente));
        when(movimientoRepository.save(any(Movimiento.class))).thenAnswer(inv -> inv.getArgument(0));

        when(cuentaRepository.findById(numeroCuenta)).thenReturn(Optional.of(cuenta));

        Movimiento m1 = new Movimiento();
        m1.setMovimientoId(1L);
        m1.setCuenta(cuenta);
        m1.setFecha(LocalDate.of(2022, 2, 12));
        m1.setValor(new BigDecimal("-200.00"));

        when(movimientoRepository.findByCuenta_NumeroCuentaOrderByFechaAscMovimientoIdAsc(numeroCuenta))
                .thenReturn(List.of(m1));

        InsufficientFundsException ex = assertThrows(InsufficientFundsException.class,
                () -> service.update(movimientoId, updateReq));

        assertEquals("Saldo no disponible", ex.getMessage());

        verify(movimientoRepository).findById(movimientoId);
        verify(movimientoRepository).save(any(Movimiento.class));
        verify(cuentaRepository).findById(numeroCuenta);
        verify(movimientoRepository).findByCuenta_NumeroCuentaOrderByFechaAscMovimientoIdAsc(numeroCuenta);

        // como revienta dentro del loop, no debe persistir el resultado final
        verify(cuentaRepository, never()).save(any(Cuenta.class));
        verify(movimientoRepository, never()).saveAll(anyList());
        verifyNoInteractions(mapper);
    }
}