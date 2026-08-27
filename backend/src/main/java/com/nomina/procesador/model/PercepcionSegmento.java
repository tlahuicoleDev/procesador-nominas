package com.nomina.procesador.model;

import jakarta.persistence.*;
import lombok.Data;

@Entity
@Table(name = "nomina_percepciones_seg")
@Data
public class PercepcionSegmento {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "cve_concepto")
    private String cveConcepto;
    
    @Column(name = "desc_concepto")
    private String descConcepto;

    @Column(name = "nue")
    private String nue;

    @Column(name = "nup")
    private String nup;

    @Column(name = "seg01")
    private String seg01;
    @Column(name = "seg02")
    private String seg02;
    @Column(name = "seg03")
    private String seg03;
    @Column(name = "seg04")
    private String seg04;
    @Column(name = "seg05")
    private String seg05;
    
}