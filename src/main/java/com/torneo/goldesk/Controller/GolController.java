package com.torneo.goldesk.Controller;

import com.torneo.goldesk.Service.GolService;
import com.torneo.goldesk.dto.gol.GolCreateDTO;
import com.torneo.goldesk.dto.gol.GolResponseDTO;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("api/goles")
public class GolController {

    private final GolService golService;

    public GolController(GolService golService) {
        this.golService = golService;
    }

    @PostMapping("/registrar-gol")
    @PreAuthorize("hasRole('ROLE_ADMIN') or @torneoSecurity.esDuenoPorParticipacion(authentication, #dto.idParticipacion)")
    public ResponseEntity<?> registrarGol(@RequestBody GolCreateDTO dto){
        golService.registrarGol(dto);
        return ResponseEntity.ok("Gol Registrado Con éxito");
    }

    @GetMapping("/buscar-x-jugador")
    @PreAuthorize("hasAnyRole('ROLE_ADMIN', 'ROLE_ORGANIZADOR', 'ROLE_DELEGADO', 'ROLE_INVITADO')")
    public ResponseEntity<List<GolResponseDTO>> obtenerGolesJugadorPartido(
            @RequestParam Integer idParticipacion) {
        return ResponseEntity.ok(golService.listarGolesPorParticipacion(idParticipacion));
    }

    @DeleteMapping("/{idGol}")
    @PreAuthorize("hasRole('ROLE_ADMIN') or @torneoSecurity.esDuenoPorGol(authentication, #idGol)")
    public ResponseEntity<String> eliminarGol(@PathVariable Integer idGol) {
        try {
            golService.eliminarGol(idGol);
            return ResponseEntity.ok("Gol eliminado y marcador actualizado correctamente.");
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Error al eliminar el gol: " + e.getMessage());
        }
    }

    @GetMapping("/tabla-goleadores/{idTorneo}")
    @PreAuthorize("hasAnyRole('ROLE_ADMIN', 'ROLE_ORGANIZADOR', 'ROLE_DELEGADO', 'ROLE_INVITADO')")
    public ResponseEntity<?> obtenerTablaGoleadoresPorTorneo(@PathVariable Long idTorneo){
        return ResponseEntity.ok(golService.obtenerTablaGoleadoresPorTorneo(idTorneo));
    }
}