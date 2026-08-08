package com.torneo.goldesk.Repository;

import com.torneo.goldesk.Entity.Equipo;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface EquipoRepository extends JpaRepository<Equipo, Integer> {

    List<Equipo> findByActivoTrue();
    List<Equipo> findByActivoFalse();

    Optional<Equipo> findByCodigoEquipo(String codigoEquipo);

    boolean existsByIdEquipoAndOrganizador_CedulaOrg(Integer idEquipo, String cedulaOrganizador);
    List<Equipo> findByOrganizador_CedulaOrg(String cedulaOrganizador);
}
