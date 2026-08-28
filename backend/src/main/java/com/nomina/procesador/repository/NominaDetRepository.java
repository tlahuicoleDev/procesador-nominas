package com.nomina.procesador.repository;

import com.nomina.procesador.model.NominaDet;
import com.nomina.procesador.model.NominaEnc;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface NominaDetRepository extends JpaRepository<NominaDet, Long> {
    List<NominaDet> findByNominaEnc(NominaEnc nominaEnc);
}