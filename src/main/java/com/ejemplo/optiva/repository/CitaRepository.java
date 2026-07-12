package com.ejemplo.optiva.repository;

import com.ejemplo.optiva.model.Cita;
import com.ejemplo.optiva.model.EstadoCita;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.time.LocalDate;
import java.util.List;

@Repository
public interface CitaRepository extends JpaRepository<Cita, Long> {

    // Para cliente
    List<Cita> findByUsuarioId(Long usuarioId);

    long countByUsuarioId(Long usuarioId);

    // Para admin
    List<Cita> findByEstado(EstadoCita estado);

    long countByEstado(EstadoCita estado);

    long countByFechaAndEstado(LocalDate fecha, EstadoCita estado);
}