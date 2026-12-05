package com.vidasana.sismed.repository;

import com.vidasana.sismed.entity.Atencion;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.Collection;
import java.util.Optional;
import java.util.Set;

public interface AtencionRepository extends JpaRepository<Atencion, Long> {

    Optional<Atencion> findByCitaId(Long citaId);

    boolean existsByCitaId(Long citaId);

    @Query("select a.cita.id from Atencion a where a.cita.id in :citaIds")
    Set<Long> findCitaIdsWithAtencion(@Param("citaIds") Collection<Long> citaIds);

    long countByFechaAtencionGreaterThanEqualAndFechaAtencionLessThan(
            LocalDateTime desde,
            LocalDateTime hasta);
}