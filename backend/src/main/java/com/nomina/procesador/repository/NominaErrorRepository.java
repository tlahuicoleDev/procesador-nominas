package com.nomina.procesador.repository;

import com.nomina.procesador.model.NominaErrores;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface NominaErrorRepository extends JpaRepository<NominaErrores, Long> {
}