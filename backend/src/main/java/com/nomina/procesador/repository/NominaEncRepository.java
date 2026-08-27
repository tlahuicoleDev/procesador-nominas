package com.nomina.procesador.repository;

import com.nomina.procesador.model.NominaEnc;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface NominaEncRepository extends JpaRepository<NominaEnc, Long> {
}