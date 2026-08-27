package com.nomina.procesador.model;

import jakarta.persistence.*;
import lombok.Data;
import java.math.BigDecimal;

@Entity
@Table(name = "nomina_det")
@Data
public class NominaDet {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "nomina_det_key")
    private Long nominaDetKey;

    @ManyToOne
    @JoinColumn(name = "nomina_key")
    private NominaEnc nominaEnc;

    @Column(name = "partida")
    private Integer partida;

    @Column(name = "cta_ctble")
    private String ctaCtble;

    @Column(name = "auxiliar")
    private String auxiliar;

    @Column(name = "cff_origen")
    private String cffOrigen;

    @Column(name = "cff_destino")
    private String cffDestino;

    @Column(name = "clave_presupuestal")
    private String clavePresupuestal;

    @Column(name = "descripcion")
    private String descripcion;

    @Column(name = "cargos")
    private BigDecimal cargos;

    @Column(name = "abonos")
    private BigDecimal abonos;
}