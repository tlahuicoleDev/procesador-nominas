package com.nomina.procesador.repository;

import com.nomina.procesador.model.DeduccionesSegmento;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface DeduccionRepository extends JpaRepository<DeduccionesSegmento, Long> {
    Optional<DeduccionesSegmento> findByCveConcepto(String cveConcepto);
}