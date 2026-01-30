package com.bank.account.application.mapper;

import com.bank.account.application.dto.MovimientoResponse;
import com.bank.account.domain.Movimiento;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface MovimientoMapper {

    @Mapping(target = "numeroCuenta", expression = "java(entity.getCuenta().getNumeroCuenta())")
    MovimientoResponse toResponse(Movimiento entity);
}
