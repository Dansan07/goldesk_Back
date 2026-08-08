package com.torneo.goldesk.Controller;

import com.torneo.goldesk.Service.TorneoEquipoService;
import com.torneo.goldesk.dto.TorneoEquipo.TorneoEquipoCreateDTO;
import com.torneo.goldesk.dto.TorneoEquipo.TorneoEquipoResponseDTO;
import com.torneo.goldesk.dto.TorneoEquipo.TorneoEquipoUpdateDTO;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("api/torneoEquipos")
public class TorneoEquipoController {

    private final TorneoEquipoService torneoEquipoService;

    public TorneoEquipoController(TorneoEquipoService torneoEquipoService) {
        this.torneoEquipoService = torneoEquipoService;
    }
    // Lectura: cualquier rol válido del ecosistema del torneo
    @GetMapping("/torneos/{idTorneo}/equipos")
    @PreAuthorize("hasAnyRole('ROLE_ADMIN', 'ROLE_ORGANIZADOR', 'ROLE_DELEGADO', 'ROLE_INVITADO')")
    public ResponseEntity<List<Map<String, Object>>> obtenerEquiposDeUnTorneo(@PathVariable Integer idTorneo) {
        List<Map<String, Object>> equipos = torneoEquipoService.listarNombresEquiposPorTorneo(idTorneo);
        return equipos.isEmpty() ? ResponseEntity.noContent().build() : ResponseEntity.ok(equipos);
    }

    @GetMapping("/torneo/{idTorneo}")
    @PreAuthorize("hasAnyRole('ROLE_ADMIN', 'ROLE_ORGANIZADOR', 'ROLE_DELEGADO', 'ROLE_INVITADO')")
    public ResponseEntity<List<TorneoEquipoResponseDTO>> listarPorTorneo(@PathVariable Integer idTorneo) {
        return ResponseEntity.ok(torneoEquipoService.listarEquiposPorTorneo(idTorneo));
    }

    // Renombrar equipo dentro de un torneo -> solo el dueno de esa participación (o admin)
    @PatchMapping("/actualizar-nombre")
    @PreAuthorize("hasRole('ROLE_ADMIN', 'ROLE_ORGANIZADOR') or @torneoSecurity.esDuenoDeParticipacion(authentication, #dto.idTorneoEquipo)")
    public ResponseEntity<?> editarNombreEquipo(@RequestBody TorneoEquipoUpdateDTO dto) {
        torneoEquipoService.actualizarNombrePersonalizado(dto);
        return ResponseEntity.ok("Nombre personalizado actualizado correctamente");
    }

    // Inscribir equipo a un torneo -> solo el dueno de ESE torneo (o admin)
    @PostMapping("/inscribir")
    @PreAuthorize("hasRole('ROLE_ADMIN') or " +
            "(@torneoSecurity.esDueno(authentication, #dto.idTorneo) and " +
            "@torneoSecurity.esDuenoDelEquipo(authentication, #dto.idEquipo))")
    public ResponseEntity<String> inscribirEquipo(@RequestBody TorneoEquipoCreateDTO dto){
        torneoEquipoService.inscribirEquipo(dto);
        return ResponseEntity.ok("Equipo inscrito en el torneo exitosamente");
    }
}