package com.torneo.goldesk.util;

import org.springframework.stereotype.Component;

import java.util.function.Predicate;

import static java.util.UUID.randomUUID;

@Component
public class UtilGoldesk {

    public String generarCodigoUnico(Predicate<String> existeCodigo) {
        String codigo;
        do {
            codigo = randomUUID().toString().substring(0, 8).toUpperCase();
        } while (existeCodigo.test(codigo));
        return codigo;
    }
}
