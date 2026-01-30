package com.bank.account.application.mapper;

import com.bank.account.application.dto.CuentaResponse;
import com.bank.account.domain.Cuenta;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface CuentaMapper {

    @Mapping(target = "clienteId", expression = "java(entity.getCliente().getClienteId())")
    CuentaResponse toResponse(Cuenta entity);
}
