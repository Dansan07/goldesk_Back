package com.torneo.goldesk.Entity;

import jakarta.persistence.*;

@Entity
@Table(name = "accesos_externos")
public class AccesosExternos {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_acceso")
    private Integer idAcceso;

    @Column(name = "codigo_acceso", unique = true, nullable = false)
    private String codigoAcceso;

    @ManyToOne
    @JoinColumn(name = "id_rol", nullable = false)
    private Rol rol;

    // DEPRECATED: se mantiene solo mientras se completa la migración a TorneoEquipo.
    // No usar en código nuevo. Se elimina en el Paso 4 de la migración.
    @Deprecated
    @ManyToOne
    @JoinColumn(name = "id_equipo")
    private Equipo equipo;

    // NUEVO: reemplaza a `equipo` como referencia real para DELEGADO
    @ManyToOne
    @JoinColumn(name = "id_torneo_equipos")
    private TorneoEquipo torneoEquipo;

    // NUEVO: identidad persistente del delegado (permite acumular varias participaciones)
    @ManyToOne
    @JoinColumn(name = "id_delegado")
    private Delegado delegado;

    // NUEVO: opcional, solo informativo — a qué jugador corresponde el título (null si es externo)
    @ManyToOne
    @JoinColumn(name = "id_jugador")
    private Jugador jugador;

    @ManyToOne
    @JoinColumn(name = "cedula_organizador")
    private Organizador organizador;       // "ORGANIZADOR", "EQUIPO", "INVITADO"

    @Column(name = "activo")
    private Boolean activo = true;

    public AccesosExternos() {
    }

    public Integer getIdAcceso() {
        return idAcceso;
    }

    public void setIdAcceso(Integer idAcceso) {
        this.idAcceso = idAcceso;
    }

    public String getCodigoAcceso() {
        return codigoAcceso;
    }

    public void setCodigoAcceso(String codigoAcceso) {
        this.codigoAcceso = codigoAcceso;
    }

    public Rol getRol() {
        return rol;
    }

    public void setRol(Rol rol) {
        this.rol = rol;
    }

    @Deprecated
    public Equipo getEquipo() {
        return equipo;
    }

    @Deprecated
    public void setEquipo(Equipo equipo) {
        this.equipo = equipo;
    }

    public TorneoEquipo getTorneoEquipo() {
        return torneoEquipo;
    }

    public void setTorneoEquipo(TorneoEquipo torneoEquipo) {
        this.torneoEquipo = torneoEquipo;
    }

    public Delegado getDelegado() {
        return delegado;
    }

    public void setDelegado(Delegado delegado) {
        this.delegado = delegado;
    }

    public Jugador getJugador() {
        return jugador;
    }

    public void setJugador(Jugador jugador) {
        this.jugador = jugador;
    }

    public Organizador getOrganizador() {
        return organizador;
    }

    public void setOrganizador(Organizador organizador) {
        this.organizador = organizador;
    }

    public Boolean getActivo() {
        return activo;
    }

    public void setActivo(Boolean activo) {
        this.activo = activo;
    }
}