package com.bank.customer.domain;

import com.bank.customer.domain.exceptions.DomainException;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ClienteDomainTest {

    @Test
    void create_shouldBuildCliente_whenValid() {
        Cliente c = Cliente.create(
                "Jose Lema", "M", 30, "ID-1", "Dir", "Tel", "1234", true
        );

        assertEquals("Jose Lema", c.getNombre());
        assertEquals("ID-1", c.getIdentificacion());
        assertTrue(c.getEstado());
    }

    @Test
    void create_shouldFail_whenEdadInvalid() {
        assertThrows(DomainException.class, () ->
                Cliente.create("X", "M", -1, "ID", "Dir", "Tel", "1234", true)
        );
    }
}
