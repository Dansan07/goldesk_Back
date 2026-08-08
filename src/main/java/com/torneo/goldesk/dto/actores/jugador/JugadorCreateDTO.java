package com.torneo.goldesk.dto.actores.jugador;

import com.torneo.goldesk.dto.actores.PersonaBaseDTO;

import java.time.LocalDate;

public class JugadorCreateDTO extends PersonaBaseDTO {

    private Boolean esDelegado;

    public JugadorCreateDTO() {
    }

    public JugadorCreateDTO(String cedula, String nombre, String apellidos, String telefono, String email, LocalDate fechaNacimiento, String urlFoto, Boolean esDelegado) {
        super(cedula, nombre, apellidos, telefono, email, fechaNacimiento, urlFoto);
        this.esDelegado = esDelegado;
    }

    public Boolean isEsDelegado() {
        return esDelegado;
    }
}
