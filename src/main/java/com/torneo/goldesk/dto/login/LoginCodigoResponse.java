package com.torneo.goldesk.dto.login;

public class LoginCodigoResponse {

    private String token;
    private String rol;
    private String nombre;
    private String codigo;
    private String torneo;          // nuevo: solo viene en flujo DELEGADO
    private Integer idTorneoEquipo; // nuevo: solo viene en flujo DELEGADO
    private String cedulaOrg;       // nuevo: solo viene en flujo DELEGADO

    public LoginCodigoResponse(String token, String rol, String nombre, String codigo, String torneo, Integer idTorneoEquipo, String cedulaOrg) {
        this.token = token;
        this.rol = rol;
        this.nombre = nombre;
        this.codigo = codigo;
        this.torneo = torneo;
        this.idTorneoEquipo = idTorneoEquipo;
        this.cedulaOrg = cedulaOrg;
    }

    public String getToken() {
        return token;
    }

    public void setToken(String token) {
        this.token = token;
    }

    public String getRol() {
        return rol;
    }

    public void setRol(String rol) {
        this.rol = rol;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public String getCodigo() {
        return codigo;
    }

    public void setCodigo(String codigo) {
        this.codigo = codigo;
    }

    public String getTorneo() {
        return torneo;
    }

    public void setTorneo(String torneo) {
        this.torneo = torneo;
    }

    public Integer getIdTorneoEquipo() {
        return idTorneoEquipo;
    }

    public void setIdTorneoEquipo(Integer idTorneoEquipo) {
        this.idTorneoEquipo = idTorneoEquipo;
    }

    public String getCedulaOrg() {
        return cedulaOrg;
    }

    public void setCedulaOrg(String cedulaOrg) {
        this.cedulaOrg = cedulaOrg;
    }
}
