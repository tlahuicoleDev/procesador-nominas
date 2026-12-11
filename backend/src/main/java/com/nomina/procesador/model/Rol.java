package com.nomina.procesador.model;

import jakarta.persistence.*;
import lombok.Data;

@Entity
@Table(name = "rol")
@Data
public class Rol {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "rol_id")
    private Long rolId;

    @Column(name = "nombre", unique = true, nullable = false, length = 30)
    private String nombre; // "CONSULTA", "CARGA", "ADMIN"

    @Column(name = "descripcion", length = 150)
    private String descripcion;
}