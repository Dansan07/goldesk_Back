package com.torneo.goldesk.Controller;

import com.torneo.goldesk.Service.TorneoService;
import com.torneo.goldesk.dto.torneo.ResumenInscripcion;
import com.torneo.goldesk.dto.torneo.TorneoCreateDTO;
import com.torneo.goldesk.dto.torneo.TorneoResponseDTO;
import com.torneo.goldesk.dto.torneo.TorneoUpdateDTO;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("api/torneos")
public class TorneoController {

    private final TorneoService torneoService;

    public TorneoController(TorneoService torneoService) {
        this.torneoService = torneoService;
    }

    // Info financiera del torneo -> solo el dueno o admin
    @GetMapping("/resumen-inscripcion/{idTorneo}")
    @PreAuthorize("hasRole('ROLE_ADMIN') or @torneoSecurity.esDueno(authentication, #idTorneo)")
    public ResponseEntity<ResumenInscripcion> resumenInscripcionTorneo(@PathVariable Integer idTorneo){
        return ResponseEntity.ok(torneoService.obtenerResumenInscripcionTorneo(idTorneo));
    }

    // Solo el propio organizador consulta sus categorías (o admin)
    @GetMapping("/categorias/{cedulaOrg}")
    @PreAuthorize("hasRole('ROLE_ADMIN') or #cedulaOrg == authentication.principal")
    public ResponseEntity<?> buscarCategorias(@PathVariable String cedulaOrg){
        return ResponseEntity.ok(torneoService.buscarCategoriasExistentes(cedulaOrg));
    }

    // Lectura general: cualquier rol con acceso al ecosistema del torneo
    @GetMapping("/{idTorneo}")
    @PreAuthorize("hasAnyRole('ROLE_ADMIN', 'ROLE_ORGANIZADOR', 'ROLE_DELEGADO', 'ROLE_INVITADO')")
    public ResponseEntity<?> obtenerTorneoUnico(@PathVariable Integer idTorneo){
        TorneoResponseDTO torneo = torneoService.obtenerTorneoUnico(idTorneo);
        return ResponseEntity.status(HttpStatus.OK).body(torneo);
    }

    @PutMapping("/recuperar/{id}")
    @PreAuthorize("hasRole('ROLE_ADMIN') or @torneoSecurity.esDueno(authentication, #id)")
    public ResponseEntity<?> recuperarTorneo(@PathVariable Integer id){
        torneoService.recuperarTorneo(id);
        Map<String, String> map = new HashMap<>();
        map.put("message","Torneo Restaurado Exitosamente" );
        return ResponseEntity.ok(map);
    }

    @PutMapping("/delete/{id}")
    @PreAuthorize("hasRole('ROLE_ADMIN') or @torneoSecurity.esDueno(authentication, #id)")
    public ResponseEntity<?> eliminarTorneo(@PathVariable Integer id){
        torneoService.eliminarTorneo(id);
        Map<String, String> map = new HashMap<>();
        map.put("message", "Torneo Eliminado Correctamente");
        return ResponseEntity.ok(map);
    }

    @PutMapping("/actualizar_torneo")
    @PreAuthorize("hasRole('ROLE_ADMIN') or @torneoSecurity.esDueno(authentication, #dto.idTorneo)")
    public ResponseEntity<?> actualizarTorneo(@RequestBody TorneoUpdateDTO dto){
        torneoService.actualizarTorneo(dto);
        Map<String, String> response = new HashMap<>();
        response.put("mensaje","Torneo actualizado Correctamente");
        return ResponseEntity.ok(response);
    }

    // Al crear, el torneo aún no existe -> se valida que la cédula del DTO sea la del token
    @PostMapping("/guardar_torneo")
    @PreAuthorize("hasRole('ROLE_ADMIN') or #dto.cedulaOrganizador == authentication.principal")
    public ResponseEntity<?> crearTorneo(@RequestBody TorneoCreateDTO dto){
        torneoService.crearTorneo(dto);
        Map<String, String> response = new HashMap<>();
        response.put("mensaje", "Nuevo Torneo Creado con éxito.");
        return ResponseEntity.ok(response);
    }

    // Listan TODOS los torneos de TODOS los organizadores -> exclusivo ADMIN
    @GetMapping
    @PreAuthorize("hasRole('ROLE_ADMIN')")
    public List<TorneoResponseDTO> listarTodos(){
        return torneoService.obtenerTodos();
    }

    @GetMapping("/activos")
    @PreAuthorize("hasRole('ROLE_ADMIN')")
    public List<TorneoResponseDTO> listarActivos(){
        return torneoService.obtenerActivos();
    }

    @GetMapping("/inactivos")
    @PreAuthorize("hasRole('ROLE_ADMIN')")
    public List<TorneoResponseDTO> listaInactivos(){
        return torneoService.obtenerInactivos();
    }
}