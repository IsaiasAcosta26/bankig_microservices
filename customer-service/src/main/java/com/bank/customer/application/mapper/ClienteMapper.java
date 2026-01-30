package com.bank.customer.application.mapper;

import com.bank.customer.application.dto.ClienteCreateRequest;
import com.bank.customer.application.dto.ClienteResponse;
import com.bank.customer.application.dto.ClienteUpdateRequest;
import com.bank.customer.domain.Cliente;
import org.mapstruct.*;

@Mapper(componentModel = "spring")
public interface ClienteMapper {

    ClienteResponse toResponse(Cliente entity);

    @Mapping(target = "clienteId", ignore = true)
    Cliente toEntity(ClienteCreateRequest request);

    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    @Mapping(target = "clienteId", ignore = true)
    @Mapping(target = "identificacion", ignore = true)
    @Mapping(target = "password", ignore = true)
    void updateEntity(ClienteUpdateRequest request, @MappingTarget Cliente entity);
}
