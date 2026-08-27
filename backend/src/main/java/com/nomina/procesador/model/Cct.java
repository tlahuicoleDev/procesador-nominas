package com.nomina.procesador.model;

import jakarta.persistence.*;
import lombok.Data;

@Entity
@Table(name = "nomina_cct_seg")
@Data
public class Cct {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "cve_cct")
    private String cveCct;

    @Column(name = "desc_cct")
    private String descCct;
    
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
    @Column(name = "seg06")
    private String seg06;
    @Column(name = "seg07")
    private String seg07;
    @Column(name = "seg08")
    private String seg08;
    @Column(name = "seg09")
    private String seg09;
    @Column(name = "seg10")
    private String seg10;
    @Column(name = "seg11")
    private String seg11;
    @Column(name = "seg12")
    private String seg12;
    @Column(name = "seg13")
    private String seg13;
    @Column(name = "seg14")
    private String seg14;
    @Column(name = "seg15")
    private String seg15;
}