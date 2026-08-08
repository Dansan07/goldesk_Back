package com.torneo.goldesk.Controller;

import com.torneo.goldesk.Service.OrganizadorService;
import com.torneo.goldesk.Service.PanelOrganizadorService;
import com.torneo.goldesk.dto.PanelOrganizador.VistaTorneoEquiposDTO;
import com.torneo.goldesk.dto.actores.organizador.*;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("api/organizadores")
public class OrganizadorController {

    private final OrganizadorService organizadorService;
    private final PanelOrganizadorService panelOrganizadorService;

    public OrganizadorController(OrganizadorService organizadorService, PanelOrganizadorService panelOrganizadorService) {
        this.organizadorService = organizadorService;
        this.panelOrganizadorService = panelOrganizadorService;
    }

    @PatchMapping("/actualizar-password")
    @PreAuthorize("hasAnyRole('ROLE_ADMIN', 'ROLE_ORGANIZADOR')")
    public ResponseEntity<?> actualizarPasswordOrg(@RequestBody ActualizaPassOrgDTO dto,
                                                   Authentication authentication) {
        try {
            if (!esAdmin(authentication)) {
                String cedulaToken = (String) authentication.getPrincipal();
                organizadorService.validarQueEsElMismoOrganizador(cedulaToken, dto.getEmail());
            }
            organizadorService.actualizarPasswordOrg(dto);
            return ResponseEntity.ok("Contraseña Actualizada Correctamente");
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @GetMapping("/{cedula}/torneos_activos")
    @PreAuthorize("hasAnyRole('ROLE_ADMIN', 'ROLE_ORGANIZADOR', 'ROLE_INVITADO', 'ROLE_DELEGADO')")
    public ResponseEntity<?> obtenerTorneosActivosDelOrganizador(@PathVariable String cedula) {
        List<Map<String, Object>> torneos = panelOrganizadorService.listarTorneosPorOrganizadorActivo(cedula);
        return torneos.isEmpty() ? ResponseEntity.noContent().build() : ResponseEntity.ok(torneos);
    }

    @GetMapping("/{cedula}/torneos")
    @PreAuthorize("hasAnyRole('ROLE_ADMIN', 'ROLE_ORGANIZADOR')")
    public ResponseEntity<?> obtenerTorneosDelOrganizador(@PathVariable String cedula,
                                                          Authentication authentication) {
        if (!esAdmin(authentication) && !authentication.getPrincipal().equals(cedula)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body("No tienes Permiso para acceder a los datos de otro organizador");
        }
        List<Map<String, Object>> torneos = panelOrganizadorService.listarTorneosPorOrganizador(cedula);
        return torneos.isEmpty() ? ResponseEntity.noContent().build() : ResponseEntity.ok(torneos);
    }

    @GetMapping("/{cedula}/panel-general")
    @PreAuthorize("hasAnyRole('ROLE_ADMIN', 'ROLE_ORGANIZADOR')")
    public ResponseEntity<?> obtenerPanel(@PathVariable String cedula, Authentication authentication) {
        if (!esAdmin(authentication) && !authentication.getPrincipal().equals(cedula)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body("No tienes Permiso para acceder a los datos de otro organizador");
        }
        return ResponseEntity.ok(panelOrganizadorService.obtenerVistaEquiposPorTorneo(cedula));
    }

    @PatchMapping("/{cedula}/recuperar")
    @PreAuthorize("hasRole('ROLE_ADMIN')")
    public ResponseEntity<String> activarOrganizador(@PathVariable String cedula){
        organizadorService.activarOrganizador(cedula);
        return ResponseEntity.ok("Organizador Activado Exitosamente");
    }

    @DeleteMapping("/{cedula}")
    @PreAuthorize("hasRole('ROLE_ADMIN')")
    public ResponseEntity<String> inactivarOrganizador(@PathVariable String cedula){
        organizadorService.inactivarOrganizador(cedula);
        return ResponseEntity.ok("Organizador se ha inhabilitado");
    }

    @PutMapping("/actualizar-datos")
    @PreAuthorize("hasAnyRole('ROLE_ADMIN', 'ROLE_ORGANIZADOR')")
    public ResponseEntity<?> actualizarOrganizador(@RequestBody ActualizaDatosOrgDTO dto,
                                                   Authentication authentication) {
        try {
            if (!esAdmin(authentication) && !authentication.getPrincipal().equals(dto.getCedula())) {
                return ResponseEntity.status(HttpStatus.FORBIDDEN)
                        .body("No tienes permiso para modificar esta cuenta");
            }
            organizadorService.actualizarOrganizador(dto);
            return ResponseEntity.ok("Datos de Organizador actualizados Correctamente");
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @PostMapping
    @PreAuthorize("hasRole('ROLE_ADMIN')")
    public ResponseEntity<OrganizadorResponseDTO> crearOrganizador(@RequestBody OrganizadorCreateDTO dto){
        OrganizadorResponseDTO organizadorCreado = organizadorService.crearOrganizador(dto);
        return ResponseEntity.status(HttpStatus.CREATED).body(organizadorCreado);
    }

    @GetMapping
    @PreAuthorize("hasRole('ROLE_ADMIN')")
    public List<OrganizadorResponseDTO> listarTodos(){
        return organizadorService.obtenerTodos();
    }

    @GetMapping("/activos")
    @PreAuthorize("hasRole('ROLE_ADMIN')")
    public List<OrganizadorResponseDTO> listarActivos(){
        return organizadorService.obtenerActivos();
    }

    @GetMapping("/inactivos")
    @PreAuthorize("hasRole('ROLE_ADMIN')")
    public List<OrganizadorResponseDTO> listaInactivos(){
        return organizadorService.obtenerInactivos();
    }

    private boolean esAdmin(Authentication authentication) {
        return authentication.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"));
    }
}