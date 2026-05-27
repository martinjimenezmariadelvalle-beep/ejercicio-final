package com.ejerciciofinal.repository;

import com.ejerciciofinal.model.Pregunta;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface PreguntaRepository extends JpaRepository<Pregunta, Long> {

    @Query("SELECT p FROM Pregunta p JOIN FETCH p.tematica t " +
           "WHERE (:tematicaId IS NULL OR t.id = :tematicaId) " +
           "AND (:tipo IS NULL OR p.tipo = :tipo) " +
           "ORDER BY p.id ASC")
    Page<Pregunta> buscarConFiltros(@Param("tematicaId") Long tematicaId,
                                    @Param("tipo") String tipo,
                                    Pageable pageable);
}
