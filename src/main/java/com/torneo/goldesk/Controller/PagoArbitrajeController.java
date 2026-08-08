package com.torneo.goldesk.Controller;

import com.torneo.goldesk.Service.PagoArbitrajeService;
import com.torneo.goldesk.dto.registroPagos.arbitraje.PagoArbitrajeCreateDTO;
import com.torneo.goldesk.dto.registroPagos.arbitraje.PagoArbitrajeResponseDTO;
import com.torneo.goldesk.dto.registroPagos.arbitraje.PagoArbitrajeUpdateDTO;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("api/pagos-arbitraje")
public class PagoArbitrajeController {

    private final PagoArbitrajeService pagoArbitrajeService;

    public PagoArbitrajeController(PagoArbitrajeService pagoArbitrajeService) {
        this.pagoArbitrajeService = pagoArbitrajeService;
    }

    @PostMapping("/registrar")
    @PreAuthorize("hasRole('ROLE_ADMIN') or @torneoSecurity.esDuenoDeParticipacion(authentication, #dto.idTorneoEquipo)")
    public ResponseEntity<?> registrarPago(@RequestBody PagoArbitrajeCreateDTO dto) {
        try {
            pagoArbitrajeService.registrarPagoArbitraje(dto);
            return new ResponseEntity<>("Pago de arbitraje registrado exitosamente", HttpStatus.CREATED);
        } catch (RuntimeException e) {
            return new ResponseEntity<>(e.getMessage(), HttpStatus.BAD_REQUEST);
        }
    }

    @PutMapping("/actualizar")
    @PreAuthorize("hasRole('ROLE_ADMIN') or @torneoSecurity.esDuenoPorPagoArbitraje(authentication, #dto.idPagoArbitraje)")
    public ResponseEntity<?> actualizarPago(@RequestBody PagoArbitrajeUpdateDTO dto) {
        try {
            pagoArbitrajeService.actualizarPagoArbitraje(dto);
            return ResponseEntity.ok("Registro de pago actualizado correctamente");
        } catch (RuntimeException e) {
            return new ResponseEntity<>(e.getMessage(), HttpStatus.NOT_FOUND);
        }
    }

    @GetMapping("/{idPagoArbitraje}")
    @PreAuthorize("hasRole('ROLE_ADMIN') or @torneoSecurity.esDuenoPorPagoArbitraje(authentication, #idPagoArbitraje)")
    public ResponseEntity<?> obtenerPago(@PathVariable Integer idPagoArbitraje) {
        try {
            PagoArbitrajeResponseDTO response = pagoArbitrajeService.mostrarPagoArbitraje(idPagoArbitraje);
            return ResponseEntity.ok(response);
        } catch (RuntimeException e) {
            return new ResponseEntity<>(e.getMessage(), HttpStatus.NOT_FOUND);
        }
    }
}