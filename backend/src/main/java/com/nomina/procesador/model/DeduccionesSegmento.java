package com.nomina.procesador.model;

import jakarta.persistence.*;
import lombok.Data;

@Entity
@Table(name = "nomina_deducciones_cta_aux")
@Data
public class DeduccionesSegmento {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "cve_concepto")
    private String cveConcepto;
    
    @Column(name = "desc_concepto")
    private String descConcepto;

    @Column(name = "cta_ctble")
    private String ctaCtble;

    @Column(name = "auxiliar")
    private String auxiliar;

    
}
