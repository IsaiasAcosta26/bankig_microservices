package com.bank.account.infrastructure;

import com.bank.account.domain.Movimiento;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;

public interface MovimientoRepository extends JpaRepository<Movimiento, Long> {
    List<Movimiento> findByCuenta_NumeroCuentaOrderByFechaAscMovimientoIdAsc(Long numeroCuenta);

    List<Movimiento> findByCuenta_Cliente_ClienteIdAndFechaBetweenOrderByFechaAscMovimientoIdAsc(
            Long clienteId, LocalDate from, LocalDate to);
}
