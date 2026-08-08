package com.torneo.goldesk.Entity;

import jakarta.persistence.*;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Entity
@Table(name = "delegados")
public class Delegado {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_delegado")
    private Integer idDelegado;

    @Column(name = "fecha_creacion")
    private LocalDateTime fechaCreacion = LocalDateTime.now();

    @Column(name = "activo")
    private Boolean activo = true;

    @Column(name = "nombre_delegado")
    private String nombreDelegado;

    @Column(name = "apellido_delegado")
    private String apellidoDelegado;

    @Column(name = "email_delegado")
    private String emailDelegado;

    @Column(name = "phone_delegado")
    private String phoneDelegado;

    @Column(name = "fecha_nacimiento")
    private LocalDate fechaNacimiento;

    @Column(name = "url_foto")
    private String urlFoto;

    @Column(name = "pass_hash_delegado")
    private String passHashDelegado;

    @OneToMany(mappedBy = "delegado", fetch = FetchType.LAZY)
    private List<TorneoEquipo> torneosEquipos;

    public Delegado() {
    }

    public Integer getIdDelegado() {
        return idDelegado;
    }

    public void setIdDelegado(Integer idDelegado) {
        this.idDelegado = idDelegado;
    }

    public LocalDateTime getFechaCreacion() {
        return fechaCreacion;
    }

    public void setFechaCreacion(LocalDateTime fechaCreacion) {
        this.fechaCreacion = fechaCreacion;
    }

    public Boolean getActivo() {
        return activo;
    }

    public void setActivo(Boolean activo) {
        this.activo = activo;
    }

    public String getNombreDelegado() {
        return nombreDelegado;
    }

    public void setNombreDelegado(String nombreDelegado) {
        this.nombreDelegado = nombreDelegado;
    }

    public String getApellidoDelegado() {
        return apellidoDelegado;
    }

    public void setApellidoDelegado(String apellidoDelegado) {
        this.apellidoDelegado = apellidoDelegado;
    }

    public String getEmailDelegado() {
        return emailDelegado;
    }

    public void setEmailDelegado(String emailDelegado) {
        this.emailDelegado = emailDelegado;
    }

    public String getPhoneDelegado() {
        return phoneDelegado;
    }

    public void setPhoneDelegado(String phoneDelegado) {
        this.phoneDelegado = phoneDelegado;
    }

    public List<TorneoEquipo> getTorneosEquipos() {
        return torneosEquipos;
    }

    public void setTorneosEquipos(List<TorneoEquipo> torneosEquipos) {
        this.torneosEquipos = torneosEquipos;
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

    public String getPassHashDelegado() {
        return passHashDelegado;
    }

    public void setPassHashDelegado(String passHashDelegado) {
        this.passHashDelegado = passHashDelegado;
    }
}