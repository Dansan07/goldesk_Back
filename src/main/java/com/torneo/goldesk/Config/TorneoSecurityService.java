package com.torneo.goldesk.Config;

import com.torneo.goldesk.Entity.TorneoEquipoJugador;
import com.torneo.goldesk.Repository.*;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.stereotype.Component;

import java.util.List;

@Component("torneoSecurity")
public class TorneoSecurityService {

    private final TorneoRepository torneoRepository;
    private final TorneoEquipoRepository torneoEquipoRepository;
    private final AccesosExternosRepository accesosExternosRepository;
    private final EquipoRepository equipoRepository;
    private final TorneoEquipoJugadorRepository torneoEquipoJugadorRepository;
    private final ParticipacionJugadorRepository participacionJugadorRepository;
    private final GolRepository golRepository;
    private final TarjetaRepository tarjetaRepository;
    private final PartidoRepository partidoRepository;
    private final PagoArbitrajeRepository pagoArbitrajeRepository;
    private final TraspasoRepository traspasoRepository;

    public TorneoSecurityService(TorneoRepository torneoRepository,
                                 TorneoEquipoRepository torneoEquipoRepository,
                                 AccesosExternosRepository accesosExternosRepository,
                                 EquipoRepository equipoRepository,
                                 TorneoEquipoJugadorRepository torneoEquipoJugadorRepository, ParticipacionJugadorRepository participacionJugadorRepository, GolRepository golRepository, TarjetaRepository tarjetaRepository, PartidoRepository partidoRepository, PagoArbitrajeRepository pagoArbitrajeRepository, TraspasoRepository traspasoRepository) {
        this.torneoRepository = torneoRepository;
        this.torneoEquipoRepository = torneoEquipoRepository;
        this.accesosExternosRepository = accesosExternosRepository;
        this.equipoRepository = equipoRepository;
        this.torneoEquipoJugadorRepository = torneoEquipoJugadorRepository;
        this.participacionJugadorRepository = participacionJugadorRepository;
        this.golRepository = golRepository;
        this.tarjetaRepository = tarjetaRepository;
        this.partidoRepository = partidoRepository;
        this.pagoArbitrajeRepository = pagoArbitrajeRepository;
        this.traspasoRepository = traspasoRepository;
    }

    // Dueño del torneo (vía equipo destino) O delegado del equipo destino (o admin)
    public boolean puedeCrearTraspaso(Authentication auth, Integer idTorneoEquipoSolicita) {
        return esDuenoODelegadoDeParticipacion(auth, idTorneoEquipoSolicita);
    }

    // Resuelve idTraspaso -> valida que sea el delegado del equipo DESTINO de esa solicitud (o dueño/admin)
    public boolean esDuenoODelegadoDeTraspaso(Authentication auth, Integer idTraspaso) {
        if (tieneRol(auth, "ADMIN")) return true;
        return traspasoRepository.findById(idTraspaso)
                .map(t -> esDuenoODelegadoDeParticipacion(auth, t.getTorneoEquipoSolicita().getIdTorneoEquipo()))
                .orElse(false);
    }

    // Resuelve idPagoArbitraje -> su participación -> su torneo -> valida dueño (o admin)
    public boolean esDuenoPorPagoArbitraje(Authentication auth, Integer idPagoArbitraje) {
        if (tieneRol(auth, "ADMIN")) return true;
        return pagoArbitrajeRepository.findByIdPagoArbitraje(idPagoArbitraje)
                .map(p -> esDuenoDeParticipacion(auth, p.getTorneoEquipo().getIdTorneoEquipo()))
                .orElse(false);
    }

    // Resuelve idPartido -> su torneo (vía el equipo local) -> valida dueño (o admin)
    public boolean esDuenoPorPartido(Authentication auth, Integer idPartido) {
        if (tieneRol(auth, "ADMIN")) return true;
        return partidoRepository.findById(idPartido)
                .map(partido -> esDuenoDeParticipacion(auth, partido.getLocal().getIdTorneoEquipo()))
                .orElse(false);
    }

    // Resuelve idTarjeta -> su participación -> su torneo -> valida dueño (o admin)
    public boolean esDuenoPorTarjeta(Authentication auth, Integer idTarjeta) {
        if (tieneRol(auth, "ADMIN")) return true;
        return tarjetaRepository.findByIdTarjeta(idTarjeta)
                .map(t -> esDuenoPorParticipacion(auth, t.getParticipacionJugador().getIdParticipacion()))
                .orElse(false);
    }

    // Resuelve idParticipacion -> su torneo -> valida que el llamante sea el organizador dueño (o admin)
    public boolean esDuenoPorParticipacion(Authentication auth, Integer idParticipacion) {
        if (tieneRol(auth, "ADMIN")) return true;
        return participacionJugadorRepository.findById(idParticipacion)
                .map(p -> esDuenoDeParticipacion(auth,
                        p.getTorneoEquipoJugador().getTorneoEquipo().getIdTorneoEquipo()))
                .orElse(false);
    }

    // Resuelve idGol -> su participación -> su torneo -> valida dueño (o admin)
    public boolean esDuenoPorGol(Authentication auth, Integer idGol) {
        if (tieneRol(auth, "ADMIN")) return true;
        return golRepository.findByIdGol(idGol)
                .map(g -> esDuenoPorParticipacion(auth, g.getParticipacionJugador().getIdParticipacion()))
                .orElse(false);
    }

    public boolean esDueno(Authentication auth, Integer idTorneo) {
        if (tieneRol(auth, "ADMIN")) return true;
        if (!tieneRol(auth, "ORGANIZADOR")) return false;
        String cedula = (String) auth.getPrincipal();
        return torneoRepository.existsByIdTorneoAndOrganizador_CedulaOrg(idTorneo, cedula);
    }

    public boolean esDuenoDelEquipo(Authentication auth, Integer idEquipo) {
        if (tieneRol(auth, "ADMIN")) return true;
        if (!tieneRol(auth, "ORGANIZADOR")) return false;
        String cedula = (String) auth.getPrincipal();
        return equipoRepository.existsByIdEquipoAndOrganizador_CedulaOrg(idEquipo, cedula);
    }

    public boolean esDuenoDeParticipacion(Authentication auth, Integer idTorneoEquipo) {
        if (tieneRol(auth, "ADMIN")) return true;
        if (!tieneRol(auth, "ORGANIZADOR")) return false;
        String cedula = (String) auth.getPrincipal();
        return torneoEquipoRepository
                .existsByIdTorneoEquipoAndTorneo_Organizador_CedulaOrg(idTorneoEquipo, cedula);
    }

    public boolean esDelegadoDeParticipacion(Authentication auth, Integer idTorneoEquipo) {
        if (tieneRol(auth, "ADMIN")) return true;
        if (!tieneRol(auth, "DELEGADO")) return false;
        Integer idDelegado = Integer.valueOf((String) auth.getPrincipal());
        return accesosExternosRepository
                .existsByDelegado_IdDelegadoAndTorneoEquipo_IdTorneoEquipoAndActivoTrue(idDelegado, idTorneoEquipo);
    }

    public boolean esDuenoODelegadoDeParticipacion(Authentication auth, Integer idTorneoEquipo) {
        return esDuenoDeParticipacion(auth, idTorneoEquipo) || esDelegadoDeParticipacion(auth, idTorneoEquipo);
    }

    public boolean esDuenoODelegadoPorInscripcion(Authentication auth, Integer idInscripcion) {
        if (tieneRol(auth, "ADMIN")) return true;
        return torneoEquipoJugadorRepository.findById(idInscripcion)
                .map(rel -> esDuenoODelegadoDeParticipacion(auth, rel.getTorneoEquipo().getIdTorneoEquipo()))
                .orElse(false);
    }

    public boolean esDuenoODelegadoDeJugador(Authentication auth, String cedulaJugador) {
        if (tieneRol(auth, "ADMIN")) return true;
        List<TorneoEquipoJugador> participaciones = torneoEquipoJugadorRepository
                .findByJugador_CedulaJugAndActivoTrue(cedulaJugador);
        return participaciones.stream()
                .anyMatch(rel -> esDuenoODelegadoDeParticipacion(auth, rel.getTorneoEquipo().getIdTorneoEquipo()));
    }

    private boolean tieneRol(Authentication auth, String rol) {
        return auth.getAuthorities().contains(new SimpleGrantedAuthority("ROLE_" + rol));
    }
}