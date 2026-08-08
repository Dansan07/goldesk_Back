package com.torneo.goldesk.Controller;

import com.torneo.goldesk.Service.EquipoService;
import com.torneo.goldesk.dto.equipo.EquipoCreateDTO;
import com.torneo.goldesk.dto.equipo.EquipoResponseDTO;
import com.torneo.goldesk.dto.equipo.EquipoUpdateDTO;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("api/equipos")
public class EquipoController {

    private final EquipoService equipoService;

    public EquipoController(EquipoService equipoService){
        this.equipoService = equipoService;
    }

    @PatchMapping("/{id}/recuperar")
    @PreAuthorize("hasRole('ROLE_ADMIN') or @torneoSecurity.esDuenoDelEquipo(authentication, #id)")
    public ResponseEntity<String> recuperarEquipo(@PathVariable Integer id){
        equipoService.recuperarEquipo(id);
        return ResponseEntity.ok("Equipo Restaurado Exitosamente");
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ROLE_ADMIN') or @torneoSecurity.esDuenoDelEquipo(authentication, #id)")
    public ResponseEntity<String> eliminarEquipo(@PathVariable Integer id){
        equipoService.eliminarEquipo(id);
        return ResponseEntity.ok("Equipo Eliminado Correctamente");
    }

    @PutMapping
    @PreAuthorize("hasRole('ROLE_ADMIN') or @torneoSecurity.esDuenoDelEquipo(authentication, #dto.id)")
    public ResponseEntity<String> actualizarEquipo(@RequestBody EquipoUpdateDTO dto){
        equipoService.actualizarEquipo(dto);
        return ResponseEntity.ok("Equipo actualizado Correctamente");
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('ROLE_ADMIN', 'ROLE_ORGANIZADOR')")
    public ResponseEntity<EquipoResponseDTO> crearEquipo(@RequestBody EquipoCreateDTO dto,
                                                         Authentication authentication){
        String cedula = (String) authentication.getPrincipal();
        EquipoResponseDTO equipoCreado = equipoService.crearEquipo(dto, cedula);
        return ResponseEntity.status(HttpStatus.CREATED).body(equipoCreado);
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('ROLE_ADMIN', 'ROLE_ORGANIZADOR', 'ROLE_DELEGADO', 'ROLE_INVITADO')")
    public List<EquipoResponseDTO> listarTodos(){
        return equipoService.obtenerTodos();
    }

    @GetMapping("/activos")
    @PreAuthorize("hasAnyRole('ROLE_ADMIN', 'ROLE_ORGANIZADOR', 'ROLE_DELEGADO', 'ROLE_INVITADO')")
    public List<EquipoResponseDTO> listarActivos(){
        return equipoService.obtenerActivos();
    }

    @GetMapping("/inactivos")
    @PreAuthorize("hasAnyRole('ROLE_ADMIN', 'ROLE_ORGANIZADOR', 'ROLE_DELEGADO', 'ROLE_INVITADO')")
    public List<EquipoResponseDTO> listaInactivos(){
        return equipoService.obtenerInactivos();
    }
}