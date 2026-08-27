package com.nomina.procesador.repository;

import com.nomina.procesador.model.NominaDet;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface NominaDetRepository extends JpaRepository<NominaDet, Long> {
}