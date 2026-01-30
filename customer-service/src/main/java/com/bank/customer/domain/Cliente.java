package com.bank.customer.domain;

import com.bank.customer.domain.exceptions.DomainException;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@Entity
@Table(name = "cliente")
public class Cliente extends Persona {

    @Column(nullable = false, length = 200)
    private String password;

    @Column(nullable = false)
    private Boolean estado = Boolean.TRUE;

    /**
     * Fábrica de dominio (útil para testear reglas sin involucrar JPA).
     */
    public static Cliente create(String nombre,
                                 String genero,
                                 Integer edad,
                                 String identificacion,
                                 String direccion,
                                 String telefono,
                                 String password,
                                 Boolean estado) {

        if (edad == null || edad < 0) {
            throw new DomainException("Edad inválida");
        }
        if (identificacion == null || identificacion.isBlank()) {
            throw new DomainException("Identificación requerida");
        }
        if (password == null || password.isBlank()) {
            throw new DomainException("Contraseña requerida");
        }

        Cliente c = new Cliente();
        c.setNombre(nombre);
        c.setGenero(genero);
        c.setEdad(edad);
        c.setIdentificacion(identificacion);
        c.setDireccion(direccion);
        c.setTelefono(telefono);
        c.setPassword(password);
        c.setEstado(estado != null ? estado : Boolean.TRUE);
        return c;
    }
}
