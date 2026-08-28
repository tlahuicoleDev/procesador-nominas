package com.nomina.procesador.model;

import jakarta.persistence.*;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "nomina_enc")
@Data
public class NominaEnc {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "nomina_key")
    private Long nominaKey;

    @Column(name = "descripcion_nomina")
    private String descripcionNomina;

    @Column(name = "anio")
    private Integer anio;

    @Column(name = "quincena")
    private Integer quincena;

    @Column(name = "extraordinaria")
    private String extraordinaria = "N";

    @Column(name = "total_percepciones")
    private BigDecimal totalPercepciones = BigDecimal.ZERO;

    @Column(name = "total_deducciones")
    private BigDecimal totalDeducciones = BigDecimal.ZERO;

    @Column(name = "neto")
    private BigDecimal neto = BigDecimal.ZERO;

    @Column(name = "cve_tipos_nomina")
    private String cveTiposNomina;

    @Column(name = "archivo_origen")
    private String archivoOrigen;

    @Column(name = "fecha_procesamiento")
    private LocalDateTime fechaProcesamiento = LocalDateTime.now();

    @Column(name = "estatus")
    private String estatus = "N";
}