package com.bank.account.infrastructure;

import com.bank.account.domain.Cuenta;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface CuentaRepository extends JpaRepository<Cuenta, Long> {
    List<Cuenta> findByCliente_ClienteId(Long clienteId);
}
