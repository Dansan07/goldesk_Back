package com.torneo.goldesk.Controller;

import com.torneo.goldesk.Service.DelegadoService;
import com.torneo.goldesk.dto.actores.delegado.DelegadoUpdateDTO;
import com.torneo.goldesk.dto.actores.organizador.ActualizaDatosOrgDTO;
import com.torneo.goldesk.dto.actores.organizador.ActualizaPassOrgDTO;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("api/delegado")
public class DelegadoController {

    private final DelegadoService delegadoService;

    public DelegadoController(DelegadoService delegadoService) {
        this.delegadoService = delegadoService;
    }

    @PatchMapping("/actualizar-password")
    @PreAuthorize("hasAnyRole('ROLE_ADMIN', 'ROLE_DELEGADO')")
    public ResponseEntity<?> actualizarPasswordOrg(@RequestBody DelegadoUpdateDTO dto) {
        try {
            delegadoService.actualizarPassDelegado(dto);
            return ResponseEntity.ok("Contraseña Actualizada Correctamente");
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @PutMapping("/actualizar-datos")
    @PreAuthorize("hasAnyRole('ROLE_ADMIN', 'ROLE_DELEGADO')")
    public ResponseEntity<?> actualizarOrganizador(@RequestBody DelegadoUpdateDTO dto) {
        try {
            delegadoService.actualizarDelegado(dto);
            return ResponseEntity.ok("Datos de Organizador actualizados Correctamente");
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }
}
