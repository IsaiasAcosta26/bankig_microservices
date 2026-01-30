package com.bank.account.infrastructure;

import com.bank.account.domain.ClientView;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ClientViewRepository extends JpaRepository<ClientView, Long> {}
