package com.torneo.goldesk.dto.login;

import jakarta.validation.constraints.NotBlank;

public class CodigoRequestDTO {
    @NotBlank(message = "El código es requerido")
    private String codigo;

    public String getCodigo() { return codigo; }
    public void setCodigo(String codigo) { this.codigo = codigo; }
}
