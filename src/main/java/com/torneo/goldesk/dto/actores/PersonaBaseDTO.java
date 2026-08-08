package com.torneo.goldesk.dto.actores;

import java.time.LocalDate;

public abstract class PersonaBaseDTO {

    protected String cedula;
    protected String nombre;
    protected String apellidos;
    protected String telefono;
    protected String email;
    protected LocalDate fechaNacimiento;
    protected String urlFoto;
    protected String passHash;

    public PersonaBaseDTO() {
    }

    public PersonaBaseDTO(String cedula, String nombre, String apellidos, String telefono, String email, LocalDate fechaNacimiento, String urlFoto) {
        this.cedula = cedula;
        this.nombre = nombre;
        this.apellidos = apellidos;
        this.telefono = telefono;
        this.email = email;
        this.fechaNacimiento = fechaNacimiento;
        this.urlFoto = urlFoto;
    }

    public PersonaBaseDTO(String nombre, String apellidos, String telefono, String email, LocalDate fechaNacimiento, String urlFoto) {
        this.nombre = nombre;
        this.apellidos = apellidos;
        this.telefono = telefono;
        this.email = email;
        this.fechaNacimiento = fechaNacimiento;
        this.urlFoto = urlFoto;
    }

    public String getCedula() {
        return cedula;
    }

    public void setCedula(String cedula) {
        this.cedula = cedula;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public String getApellidos() {
        return apellidos;
    }

    public void setApellidos(String apellidos) {
        this.apellidos = apellidos;
    }

    public String getTelefono() {
        return telefono;
    }

    public void setTelefono(String telefono) {
        this.telefono = telefono;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public LocalDate getFechaNacimiento() {
        return fechaNacimiento;
    }

    public void setFechaNacimiento(LocalDate fechaNacimiento) {
        this.fechaNacimiento = fechaNacimiento;
    }

    public String getUrlFoto() {
        return urlFoto;
    }

    public void setUrlFoto(String urlFoto) {
        this.urlFoto = urlFoto;
    }

    public String getPassHash() {
        return passHash;
    }

    public void setPassHash(String passHash) {
        this.passHash = passHash;
    }
}
