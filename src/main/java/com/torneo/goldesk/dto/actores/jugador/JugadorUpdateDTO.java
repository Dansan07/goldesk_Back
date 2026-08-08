package com.torneo.goldesk.dto.actores.jugador;

import com.torneo.goldesk.dto.actores.PersonaBaseDTO;

public class JugadorUpdateDTO extends PersonaBaseDTO {

    private Integer idJugador;
    private Boolean esDelegado;


    public Integer getIdJugador() {
        return idJugador;
    }

    public void setIdJugador(Integer idJugador) {
        this.idJugador = idJugador;
    }

    public Boolean isEsDelegado() {
        return esDelegado;
    }

    public void setEsDelegado(Boolean esDelegado) {
        this.esDelegado = esDelegado;
    }
}
