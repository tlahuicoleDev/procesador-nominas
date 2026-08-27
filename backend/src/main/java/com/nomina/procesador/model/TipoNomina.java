package com.nomina.procesador.model;

import jakarta.persistence.*;
import lombok.Data;

@Entity
@Table(name = "nomina_tipos")
@Data
public class TipoNomina {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "tipo_nomina_key")
    private Long tipoNominaKey;

    @Column(name = "cve_tipo")
    private String cveTipo; // "F", "S", "E", "H"

    @Column(name = "cod_pago_excel")
    private String codPagoExcel; // 90 al 97
    
    @Column(name = "desc_tipo_nom")
    private String descTipoNom;

    @Column(name = "cta_cxp")
    private String ctaCxp;

    @Column(name = "cve_beneficiario")
    private String cveBeneficiario;

    @Column(name = "nup")
    private String nup;

    @Column(name = "tipo_ff")
    private String tipoff;

    @Column(name = "cff")
    private String cff;

}