package com.nomina.procesador.repository;

import com.nomina.procesador.model.NominaEnc;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface NominaEncRepository extends JpaRepository<NominaEnc, Long> {
    List<NominaEnc> findByAnioAndQuincena(int anio, int quincena);
}