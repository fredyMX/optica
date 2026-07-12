package com.ejemplo.optiva.repository;

import com.ejemplo.optiva.model.Paciente;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.time.LocalDate;
import java.util.List;

@Repository
public interface PacienteRepository extends JpaRepository<Paciente, Long> {
    long countByFechaConsulta(LocalDate fecha);

    List<Paciente> findByFechaConsulta(LocalDate fecha);

    long countByEstado(String estado);

    List<Paciente> findByEstado(String estado);
}