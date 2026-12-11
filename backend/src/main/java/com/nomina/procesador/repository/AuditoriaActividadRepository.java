package com.nomina.procesador.repository;

import com.nomina.procesador.model.AuditoriaActividad;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface AuditoriaActividadRepository extends JpaRepository<AuditoriaActividad, Long> {
    List<AuditoriaActividad> findByUsuarioId(Long usuarioId);
}