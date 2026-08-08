package com.torneo.goldesk.Controller;

import com.torneo.goldesk.Service.Authenticator.AuthService;
import com.torneo.goldesk.Service.Authenticator.JwtService;
import com.torneo.goldesk.Service.OrganizadorService;
import com.torneo.goldesk.dto.login.CodigoRequestDTO;
import com.torneo.goldesk.dto.login.LoginRequestDTO;
import io.jsonwebtoken.Claims;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;
@RestController
@RequestMapping("api/auth")
public class AuthController {

    private final AuthService authService;
    private final OrganizadorService organizadorService;
    private final JwtService jwtService;

    public AuthController(AuthService authService, OrganizadorService organizadorService, JwtService jwtService) {
        this.authService = authService;
        this.organizadorService = organizadorService;
        this.jwtService = jwtService;
    }

    @PostMapping("/acceso-codigo")
    public ResponseEntity<?> loginPorCodigo(@Valid @RequestBody CodigoRequestDTO dto,
                                            @RequestHeader(value = "Authorization", required = false) String authHeader) {
        String idDelegadoExistente = null;
        if (authHeader != null && authHeader.startsWith("Bearer ")) {
            try {
                Claims claims = jwtService.extraerClaims(authHeader.substring(7));
                if ("DELEGADO".equals(claims.get("rol", String.class))) {
                    idDelegadoExistente = claims.getSubject();
                }
            } catch (Exception ignored) { }
        }
        return ResponseEntity.ok(authService.loginPorCodigo(dto.getCodigo(), idDelegadoExistente));
    }

    //Valida el inicio de sesión del organizador
    @PostMapping("/login-organizador")
    public ResponseEntity<?> loginOrganizador(@Valid @RequestBody LoginRequestDTO loginDto) {
        try {
            return ResponseEntity.ok(authService.loginOrganizador(loginDto));
        } catch (RuntimeException e) {
            // Retornamos 401 si falla la autenticación
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(e.getMessage());
        }
    }

    @PatchMapping("/actualizar-password/{email}")
    public ResponseEntity<String> actualizarPasswordOrg(@PathVariable String email){
        authService.recuperarPasswordOrg(email);
        return ResponseEntity.ok("Contraseña Actualizada Correctamente");
    }
}
