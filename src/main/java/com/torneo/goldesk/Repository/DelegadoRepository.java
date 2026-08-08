package com.torneo.goldesk.Repository;

import com.torneo.goldesk.Entity.Delegado;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface DelegadoRepository extends JpaRepository<Delegado, Integer> {

    Optional<Delegado> findByIdDelegadoAndActivoTrue(Integer idDelegado);

    Optional<Delegado> findByEmailDelegadoAndPassHashDelegado(String emailDelegado, String passHashDelegado);

    Optional<Delegado> findByEmailDelegado(String emailDelegado);
}