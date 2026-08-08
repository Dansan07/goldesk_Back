package com.torneo.goldesk.Repository;

import com.torneo.goldesk.Entity.AccesosExternos;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface AccesosExternosRepository extends JpaRepository<AccesosExternos, Integer> {

    Optional<AccesosExternos> findByCodigoAccesoAndActivoTrue(String codigoAcceso);

    // NUEVO: para el traspaso de delegado — encuentra el acceso activo actual de una participación
    Optional<AccesosExternos> findByTorneoEquipo_IdTorneoEquipoAndRol_TipoRolAndActivoTrue(
            Integer idTorneoEquipo, String tipoRol);

    // NUEVO: para el bean de seguridad — valida que el delegado autenticado es dueño de esta participación
    boolean existsByDelegado_IdDelegadoAndTorneoEquipo_IdTorneoEquipoAndActivoTrue(
            Integer idDelegado, Integer idTorneoEquipo);

    Optional<AccesosExternos> findByTorneoEquipo_IdTorneoEquipoAndRol_TipoRol(Integer idTorneoEquipo, String delegado);

    Optional<AccesosExternos> findByCodigoAcceso(String codigo);
}