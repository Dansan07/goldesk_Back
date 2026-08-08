package com.torneo.goldesk.Service.Authenticator;

import com.torneo.goldesk.Entity.*;
import com.torneo.goldesk.Exception.ResourceNotFoundException;
import com.torneo.goldesk.Repository.*;
import com.torneo.goldesk.Service.MessageService;
import com.torneo.goldesk.Service.OrganizadorService;
import com.torneo.goldesk.dto.actores.delegado.DelegadoRequestDTO;
import com.torneo.goldesk.dto.login.LoginCodigoResponse;
import com.torneo.goldesk.dto.login.LoginRequestDTO;
import jakarta.transaction.Transactional;
import org.jspecify.annotations.NonNull;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

@Service
public class AuthService {

    private final AccesosExternosRepository accesosExternosRepository;
    private final JwtService jwtService;
    private final TorneoEquipoRepository torneoEquipoRepository;
    private final DelegadoRepository delegadoRepository;
    private final OrganizadorRepository organizadorRepository;
    private final OrganizadorService organizadorService;
    private final PasswordEncoder passwordEncoder;
    private final RolRepository rolRepository;
    private final MessageService messageService;

    public AuthService(AccesosExternosRepository accesosExternosRepository, JwtService jwtService,
                       TorneoEquipoRepository torneoEquipoRepository, TorneoRepository torneoRepository, DelegadoRepository delegadoRepository,
                       OrganizadorRepository organizadorRepository, OrganizadorService organizadorService,
                       PasswordEncoder passwordEncoder, RolRepository rolRepository, MessageService messageService) {
        this.accesosExternosRepository = accesosExternosRepository;
        this.jwtService = jwtService;
        this.torneoEquipoRepository = torneoEquipoRepository;
        this.delegadoRepository = delegadoRepository;
        this.organizadorRepository = organizadorRepository;
        this.organizadorService = organizadorService;
        this.passwordEncoder = passwordEncoder;
        this.rolRepository = rolRepository;
        this.messageService = messageService;
    }

    @Transactional
    public LoginCodigoResponse accesoPorCodigo(String codigo, Integer idDelegadoActual) {
        // 1. Buscar el acceso por el código ingresado
        AccesosExternos acceso = accesosExternosRepository.findByCodigoAcceso(codigo)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Código no encontrado"));

        // 2. Verificar si el código está activo
        if (!Boolean.TRUE.equals(acceso.getActivo())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Este código ya no está activo");
        }

        // 3. Lógica de reclamo segura (evitando NullPointerException)
        if (acceso.getDelegado() == null) {
            // El código está libre -> Asignar/crear delegado o asociar idDelegadoActual
            Delegado delegado = (idDelegadoActual != null)
                    ? delegadoRepository.findById(idDelegadoActual).orElseGet(() -> delegadoRepository.save(new Delegado()))
                    : delegadoRepository.save(new Delegado());

            acceso.setDelegado(delegado);
            accesosExternosRepository.save(acceso); // UPDATE al registro existente
        } else if (idDelegadoActual != null && !acceso.getDelegado().getIdDelegado().equals(idDelegadoActual)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Este código ya fue reclamado por otro usuario");
        }

        // 4. Generar Token JWT usando tu JwtService
        String token = jwtService.generarToken(String.valueOf(acceso.getDelegado().getIdDelegado()), "DELEGADO");

        String cedulaOrg = (acceso.getOrganizador() != null) ? acceso.getOrganizador().getCedulaOrg() : null;
        String nombreTorneo = (acceso.getTorneoEquipo() != null && acceso.getTorneoEquipo().getTorneo() != null)
                ? acceso.getTorneoEquipo().getTorneo().getNombreTorneo() : "";
        Integer idTorneoEquipo = (acceso.getTorneoEquipo() != null)
                ? acceso.getTorneoEquipo().getIdTorneoEquipo() : null;
        String nombreDelegado = (acceso.getDelegado() != null)
                ? acceso.getDelegado().getNombreDelegado() : "DELEGADO";

        return new LoginCodigoResponse(
                token,
                "DELEGADO",
                nombreDelegado,
                acceso.getCodigoAcceso(),
                nombreTorneo,
                idTorneoEquipo,
                cedulaOrg
        );
    }

    @Transactional
    public Map<String, Object> loginPorCodigo(String codigo, String idDelegadoExistente) {

        // 1. ¿El código corresponde a una participación (torneo_equipo)? -> DELEGADO
        Optional<TorneoEquipo> participacion = torneoEquipoRepository.findByCodigoDelegado(codigo);
        if (participacion.isPresent()) {
            return loginDelegado(codigo, participacion.get(), idDelegadoExistente);
        }

        // 2. ¿El código pertenece a un organizador (código de invitado)? -> INVITADO
        Optional<Organizador> org = organizadorRepository.findByCodigoInvitado(codigo);
        if (org.isPresent()) {
            AccesosExternos nuevoAcceso = accesosExternosRepository
                    .findByCodigoAccesoAndActivoTrue(codigo)
                    .orElseGet(() -> crearNuevoAccesoInvitado(codigo, org.get()));
            return generarRespuestaInvitado(nuevoAcceso);
        }

        throw new RuntimeException("El código no existe en ninguna base de datos.");
    }

    private Map<String, Object> loginDelegado(String codigo, TorneoEquipo participacion, String idDelegadoExistente) {

        Delegado delegado;

        // 1. Determinar el delegado correspondiente
        if (participacion.getDelegado() != null) {
            // La participación ya tiene un delegado asignado en torneo_equipo
            delegado = participacion.getDelegado();
        } else if (idDelegadoExistente != null) {
            // No tiene delegado asignado, pero el usuario ya tenía sesión activa como Delegado
            delegado = delegadoRepository.findById(Integer.valueOf(idDelegadoExistente))
                    .orElseThrow(() -> new ResourceNotFoundException("Sesión de delegado inválida"));

            // Vincular la nueva participación al delegado activo
            participacion.setDelegado(delegado);
            torneoEquipoRepository.save(participacion);
        } else {
            // Primer ingreso: Crear nuevo registro de Delegado y asignárselo a la participación
            delegado = new Delegado();
            delegado = delegadoRepository.save(delegado);

            participacion.setDelegado(delegado);
            torneoEquipoRepository.save(participacion);
        }

        // 2. Registrar/actualizar en accesos_externos para trazabilidad u observaciones
        crearOActualizarAccesoParticipacion(codigo, participacion, delegado);

        // 3. Extraer cédula/datos del organizador para el payload de respuesta
        String cedulaOrg = null;
        if (participacion.getTorneo() != null && participacion.getTorneo().getOrganizador() != null) {
            cedulaOrg = participacion.getTorneo().getOrganizador().getCedulaOrg();
        }

        // 4. Generar Token JWT
        String token = jwtService.generarToken(String.valueOf(delegado.getIdDelegado()), "DELEGADO");

        return getObjectMap(participacion, token, cedulaOrg);
    }

    private void crearOActualizarAccesoParticipacion(String codigo, TorneoEquipo participacion, Delegado delegado) {
        // 1. Buscar primero por el código que ya existe en la base de datos
        AccesosExternos acceso = accesosExternosRepository.findByCodigoAcceso(codigo)
                .orElseGet(() -> {
                    // Solo si de verdad no existía el código en la BD, creamos uno nuevo
                    AccesosExternos nuevo = new AccesosExternos();
                    nuevo.setCodigoAcceso(codigo);
                    nuevo.setTorneoEquipo(participacion);
                    nuevo.setOrganizador(participacion.getTorneo().getOrganizador());
                    nuevo.setDelegado(delegado);
                    nuevo.setRol(rolRepository.findByTipoRol("DELEGADO")
                            .orElseThrow(() -> new ResourceNotFoundException("Rol DELEGADO no encontrado")));
                    return nuevo;
                });

        // 2. Actualizar las relaciones (Esto ejecutará un UPDATE en PostgreSQL)
        acceso.setTorneoEquipo(participacion);
        acceso.setDelegado(delegado);
        acceso.setOrganizador(participacion.getTorneo().getOrganizador());
        acceso.setActivo(true);

        accesosExternosRepository.save(acceso);
    }

    private static @NonNull Map<String, Object> getObjectMap(TorneoEquipo participacion, String token, String cedulaOrg) {
        Map<String, Object> respuesta = new HashMap<>();
        respuesta.put("token", token);
        respuesta.put("rol", "DELEGADO");
        respuesta.put("nombre", participacion.getNombrePersonalizado() != null ?
                participacion.getNombrePersonalizado() : "Equipo");
        respuesta.put("torneo", participacion.getTorneo() != null ? participacion.getTorneo().getNombreTorneo() : "");
        respuesta.put("idTorneo", participacion.getTorneo().getIdTorneo());
        respuesta.put("idTorneoEquipo", participacion.getIdTorneoEquipo());
        respuesta.put("cedulaOrg", cedulaOrg);
        DelegadoRequestDTO delegadoRequestDTO = new DelegadoRequestDTO(
                participacion.getDelegado().getNombreDelegado(),
                participacion.getDelegado().getApellidoDelegado(),
                participacion.getDelegado().getPhoneDelegado(),
                participacion.getDelegado().getEmailDelegado(),
                participacion.getDelegado().getFechaNacimiento(),
                participacion.getDelegado().getUrlFoto()
        );
        respuesta.put("delegado", delegadoRequestDTO);
        return respuesta;
    }

    private AccesosExternos crearNuevoAccesoInvitado(String codigo, Organizador org) {
        AccesosExternos nuevo = new AccesosExternos();
        nuevo.setCodigoAcceso(codigo);
        nuevo.setOrganizador(org);
        nuevo.setRol(rolRepository.findByTipoRol("INVITADO")
                .orElseThrow(() -> new RuntimeException("Rol INVITADO no encontrado")));
        nuevo.setActivo(true);
        return accesosExternosRepository.save(nuevo);
    }

    private Map<String, Object> generarRespuestaInvitado(AccesosExternos acceso) {
        String cedula = acceso.getOrganizador().getCedulaOrg();
        String token = jwtService.generarToken(cedula, "INVITADO");

        Map<String, Object> respuesta = new HashMap<>();
        respuesta.put("token", token);
        respuesta.put("rol", "INVITADO");
        respuesta.put("nombre", "Invitado de " + acceso.getOrganizador().getNombreOrg());
        respuesta.put("codigo", cedula);
        return respuesta;
    }

    public Map<String, Object> loginOrganizador(LoginRequestDTO loginDTO) {
        Organizador org = organizadorRepository.findByEmailOrg(loginDTO.getEmail())
                .orElseThrow(() -> new RuntimeException("Credenciales incorrectas"));

        if (!passwordEncoder.matches(loginDTO.getPassword(), org.getPassHashOrg())) {
            throw new RuntimeException("Credenciales incorrectas");
        }
        if (!org.getActivo()) {
            throw new RuntimeException("El usuario se encuentra inhabilitado");
        }

        String token = jwtService.generarToken(org.getCedulaOrg(), org.getRol().getTipoRol());

        return Map.of(
                "token", token,
                "perfil", organizadorService.convertirADTO(org)
        );
    }


    @Transactional
    public void recuperarPasswordOrg(String email) {
        Organizador organizador = organizadorRepository.findByEmailOrg(email)
                .orElseThrow(() -> new RuntimeException("El correo electrónico no existe"));

        String passwordTemporal = organizadorService.generarCodigoInvitado(7).toUpperCase();
        organizador.setPassHashOrg(passwordEncoder.encode(passwordTemporal));
        organizadorRepository.save(organizador);

        messageService.recuperarPasswordOrg(organizadorService.convertirADTO(organizador), passwordTemporal);
    }
}