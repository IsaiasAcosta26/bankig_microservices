package com.bank.account.application.service;

import com.bank.account.application.dto.ReporteEstadoCuentaItem;
import com.bank.account.domain.Movimiento;
import com.bank.account.infrastructure.MovimientoRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ReporteService {

    private final MovimientoRepository movimientoRepository;

    @Transactional(readOnly = true)
    public List<ReporteEstadoCuentaItem> estadoCuenta(Long clienteId, LocalDate from, LocalDate to) {
        List<Movimiento> movimientos = movimientoRepository
                .findByCuenta_Cliente_ClienteIdAndFechaBetweenOrderByFechaAscMovimientoIdAsc(clienteId, from, to);

        return movimientos.stream().map(m -> ReporteEstadoCuentaItem.builder()
                .fecha(m.getFecha())
                .cliente(m.getCuenta().getCliente().getNombre())
                .numeroCuenta(m.getCuenta().getNumeroCuenta())
                .tipo(m.getCuenta().getTipoCuenta())
                .saldoInicial(m.getCuenta().getSaldoInicial())
                .estado(m.getCuenta().getEstado())
                .movimiento(m.getValor())
                .saldoDisponible(m.getSaldo())
                .build()
        ).toList();
    }
}
