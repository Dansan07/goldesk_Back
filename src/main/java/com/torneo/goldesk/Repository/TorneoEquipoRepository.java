package com.torneo.goldesk.Repository;

import com.torneo.goldesk.Entity.TorneoEquipo;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface TorneoEquipoRepository extends JpaRepository<TorneoEquipo, Integer> {

    Optional<TorneoEquipo> findByTorneo_IdTorneoAndEquipo_IdEquipo(Integer idTorneo, Integer idEquipo);
    List<TorneoEquipo> findByTorneo_IdTorneo(Integer idTorneo);
    Optional<TorneoEquipo> findByIdTorneoEquipo(Integer idTorneoEquipo);
    List<TorneoEquipo> findByTorneo_IdTorneoAndEquipoActivoTrue(Integer idTorneo);

    // Buscar el registro por el código de delegado suministrado
    Optional<TorneoEquipo> findByCodigoDelegado(String codigoDelegado);
    // Buscar si un delegado específico ya está asignado en este torneo_equipo
    Optional<TorneoEquipo> findByDelegado_IdDelegado(Integer idDelegado);
    // Buscar equipos de un torneo sin delegado asignado
    List<TorneoEquipo> findByDelegadoIsNull();

    boolean existsByIdTorneoEquipoAndTorneo_Organizador_CedulaOrg(Integer idTorneoEquipo, String cedulaOrganizador);
}