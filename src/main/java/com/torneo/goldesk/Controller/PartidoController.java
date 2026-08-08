package com.torneo.goldesk.Controller;

import com.torneo.goldesk.Service.PartidoService;
import com.torneo.goldesk.dto.partido.FiltroHistorialPartidos;
import com.torneo.goldesk.dto.partido.PartidoCreateDTO;
import com.torneo.goldesk.dto.partido.PartidoResDuplicateDTO;
import com.torneo.goldesk.dto.planillaDigital.PlanillaDigitalDTO;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("api/partidos")
public class PartidoController {

    private final PartidoService partidoService;

    public PartidoController(PartidoService partidoService) {
        this.partidoService = partidoService;
    }

    @GetMapping("/historial-partidos")
    @PreAuthorize("hasAnyRole('ROLE_ADMIN', 'ROLE_ORGANIZADOR', 'ROLE_DELEGADO', 'ROLE_INVITADO')")
    public ResponseEntity<?> listaPartidosPorTorneo(@ModelAttribute FiltroHistorialPartidos filtro){
        return ResponseEntity.ok(partidoService.listaPartidosPorTorneo(filtro));
    }

    @PatchMapping("/participacion/{idParticipacion}/dorsal/{dorsal}")
    @PreAuthorize("hasRole('ROLE_ADMIN') or @torneoSecurity.esDuenoPorParticipacion(authentication, #idParticipacion)")
    public ResponseEntity<?> actualizarDorsal(@PathVariable Integer idParticipacion, @PathVariable String dorsal) {
        partidoService.actualizarDorsalManual(idParticipacion, dorsal);
        return ResponseEntity.ok("Dorsal actualizado correctamente");
    }

    @GetMapping("/{idPartido}/ver-planilla")
    @PreAuthorize("hasAnyRole('ROLE_ADMIN', 'ROLE_ORGANIZADOR', 'ROLE_DELEGADO', 'ROLE_INVITADO')")
    public ResponseEntity<PlanillaDigitalDTO> abrirPlanillaDigital(@PathVariable Integer idPartido) {
        return ResponseEntity.ok(partidoService.abrirPlanillaDigital(idPartido));
    }

    @PostMapping("/{idPartido}/iniciar")
    @PreAuthorize("hasRole('ROLE_ADMIN') or @torneoSecurity.esDuenoPorPartido(authentication, #idPartido)")
    public ResponseEntity<?> iniciarPartido(@PathVariable Integer idPartido) {
        try {
            partidoService.iniciarPartido(idPartido);
            return ResponseEntity.ok("Partido iniciado correctamente. Las participaciones han sido generadas.");
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @PostMapping("/{idPartido}/finalizar")
    @PreAuthorize("hasRole('ROLE_ADMIN') or @torneoSecurity.esDuenoPorPartido(authentication, #idPartido)")
    public ResponseEntity<?> finalizarPartido(@PathVariable Integer idPartido){
        partidoService.finalizarPartido(idPartido);
        return ResponseEntity.ok("El partido ha Finalizado con éxito.");
    }

    @PostMapping("/programar-partido")
    @PreAuthorize("hasRole('ROLE_ADMIN') or @torneoSecurity.esDueno(authentication, #dto.idTorneo)")
    public ResponseEntity<PartidoResDuplicateDTO> programarPartido(@RequestBody PartidoCreateDTO dto){
        PartidoResDuplicateDTO mensaje = partidoService.programarPartido(dto);
        return ResponseEntity.ok(mensaje);
    }
}