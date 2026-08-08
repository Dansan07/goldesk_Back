package com.torneo.goldesk.Controller;

import com.torneo.goldesk.Service.PagoTarjetaService;
import com.torneo.goldesk.Service.TarjetaService;
import com.torneo.goldesk.dto.tarjeta.TarjetaCreateDTO;
import com.torneo.goldesk.dto.tarjeta.TarjetaResponseDTO;
import com.torneo.goldesk.dto.registroPagos.tarjetas.TarjetaTorneoResponse;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("api/tarjetas")
public class TarjetaController {

    private final TarjetaService tarjetaService;
    private final PagoTarjetaService pagoTarjetaService;

    public TarjetaController(TarjetaService tarjetaService, PagoTarjetaService pagoTarjetaService) {
        this.tarjetaService = tarjetaService;
        this.pagoTarjetaService = pagoTarjetaService;
    }

    // Dinero real -> solo dueño de la tarjeta (o admin)
    @PostMapping("/registrar_pago_tarjeta")
    @PreAuthorize("hasRole('ROLE_ADMIN') or @torneoSecurity.esDuenoPorTarjeta(authentication, #map['idTarjeta'])")
    public ResponseEntity<?> registarPagoTarjeta(@RequestBody Map<String, Object> map){
        pagoTarjetaService.registarPagoTarjeta(map);
        Map<String, String> response = new HashMap<>();
        response.put("mensaje", "Pago Registrado con éxito");
        return ResponseEntity.ok(response);
    }

    @GetMapping("/{idTorneo}")
    @PreAuthorize("hasAnyRole('ROLE_ADMIN', 'ROLE_ORGANIZADOR')")
    public ResponseEntity<?> obtenerTarjetasPorTorneo(@PathVariable Integer idTorneo,
                                                      @RequestParam(required = false) String estadoPago){
        List<TarjetaTorneoResponse> tarjetas = tarjetaService.obtenerTarjetasTorneo(idTorneo, estadoPago);
        if (tarjetas.isEmpty()) {
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.ok(tarjetas);
    }

    @GetMapping("/buscar-x-torneo/{idTorneo}")
    @PreAuthorize("hasAnyRole('ROLE_ADMIN', 'ROLE_ORGANIZADOR')")
    public ResponseEntity<List<TarjetaResponseDTO>> listarPorTorneo(@PathVariable Integer idTorneo) {
        List<TarjetaResponseDTO> tarjetas = tarjetaService.obtenerHistorialTarjetas(idTorneo);
        return ResponseEntity.ok(tarjetas);
    }

    @PostMapping("/registrar-tarjeta")
    @PreAuthorize("hasRole('ROLE_ADMIN') or @torneoSecurity.esDuenoPorParticipacion(authentication, #dto.idParticipacion)")
    public ResponseEntity<?> registrar(@RequestBody TarjetaCreateDTO dto) {
        tarjetaService.registrarTarjeta(dto);
        return ResponseEntity.ok("Tarjeta registrada con éxito");
    }

    @GetMapping("/buscar-x-jugador")
    @PreAuthorize("hasAnyRole('ROLE_ADMIN', 'ROLE_ORGANIZADOR', 'ROLE_DELEGADO', 'ROLE_INVITADO')")
    public List<TarjetaResponseDTO> buscarTarjetasPorParticipacion(@RequestParam Integer idParticipacion,
                                                                   @RequestParam String tipoTarjeta) {
        return tarjetaService.obtenerTarjetasPorParticipacion(idParticipacion, tipoTarjeta);
    }

    @DeleteMapping("/{idTarjeta}")
    @PreAuthorize("hasRole('ROLE_ADMIN') or @torneoSecurity.esDuenoPorTarjeta(authentication, #idTarjeta)")
    public ResponseEntity<String> eliminar(@PathVariable Integer idTarjeta) {
        tarjetaService.eliminarTarjeta(idTarjeta);
        return ResponseEntity.ok("Tarjeta eliminada correctamente");
    }
}