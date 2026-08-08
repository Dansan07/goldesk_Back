package com.torneo.goldesk.dto.actores.delegado;

import com.torneo.goldesk.dto.actores.PersonaBaseDTO;

import java.time.LocalDate;

public class DelegadoRequestDTO extends PersonaBaseDTO {

    public DelegadoRequestDTO(String nombre, String apellidos, String telefono, String email, LocalDate fechaNacimiento, String urlFoto) {
        super(nombre, apellidos, telefono, email, fechaNacimiento, urlFoto);
    }
}
