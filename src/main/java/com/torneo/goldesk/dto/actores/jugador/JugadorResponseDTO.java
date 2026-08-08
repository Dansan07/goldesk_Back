package com.torneo.goldesk.dto.actores.jugador;

import com.torneo.goldesk.dto.actores.PersonaBaseDTO;

import java.time.LocalDate;

public class JugadorResponseDTO extends PersonaBaseDTO {

    private Integer idJugador;
    private Integer idTorneoEquipoJugador;
    private String urlFoto;
    private Boolean esDelegado;

    public JugadorResponseDTO() {
    }

    public JugadorResponseDTO(String cedula, String nombre, String apellidos, String telefono, String email, LocalDate fechaNacimiento, Integer idJugador, Integer idTorneoEquipoJugador, String urlFoto, Boolean esDelegado) {
        super(cedula, nombre, apellidos, telefono, email, fechaNacimiento, urlFoto);
        this.idJugador = idJugador;
        this.idTorneoEquipoJugador = idTorneoEquipoJugador;
        this.esDelegado = esDelegado;
    }

    public Integer getIdJugador() {
        return idJugador;
    }

    public String getUrlFoto() {
        return urlFoto;
    }

    public Boolean isEsDelegado() {
        return esDelegado;
    }

    public Integer getIdTorneoEquipoJugador() {
        return idTorneoEquipoJugador;
    }
}
