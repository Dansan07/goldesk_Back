package com.torneo.goldesk.dto.TorneoEquipo;

import com.torneo.goldesk.Entity.Equipo;
import com.torneo.goldesk.Entity.Torneo;

public class TorneoEquipoCreateDTO {

    private Integer idTorneoEquipo;
    private Integer idTorneo;
    private Integer idEquipo;
    private String nombrePersonalizado;
    private boolean equipoActivo;

    public TorneoEquipoCreateDTO() {
    }

    public Integer getIdTorneoEquipo() {
        return idTorneoEquipo;
    }

    public void setIdTorneoEquipo(Integer idTorneoEquipo) {
        this.idTorneoEquipo = idTorneoEquipo;
    }

    public Integer getIdTorneo() {
        return idTorneo;
    }

    public void setIdTorneo(Integer idTorneo) {
        this.idTorneo = idTorneo;
    }

    public Integer getIdEquipo() {
        return idEquipo;
    }

    public void setIdEquipo(Integer idEquipo) {
        this.idEquipo = idEquipo;
    }

    public String getNombrePersonalizado() {
        return nombrePersonalizado;
    }

    public void setNombrePersonalizado(String nombrePersonalizado) {
        this.nombrePersonalizado = nombrePersonalizado;
    }

    public boolean isEquipoActivo() {
        return equipoActivo;
    }

    public void setEquipoActivo(boolean equipoActivo) {
        this.equipoActivo = equipoActivo;
    }
}
