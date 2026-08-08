package com.torneo.goldesk.dto.actores.delegado;

import com.torneo.goldesk.dto.actores.PersonaBaseDTO;

import java.time.LocalDate;

public class DelegadoUpdateDTO extends PersonaBaseDTO {

    private Integer idDelegado;

    public DelegadoUpdateDTO(String nombre, String apellidos, String telefono, String email, LocalDate fechaNacimiento, String urlFoto, Integer idDelegado) {
        super(nombre, apellidos, telefono, email, fechaNacimiento, urlFoto);
        this.idDelegado = idDelegado;
    }

    public Integer getIdDelegado() {
        return idDelegado;
    }

    public void setIdDelegado(Integer idDelegado) {
        this.idDelegado = idDelegado;
    }
}
