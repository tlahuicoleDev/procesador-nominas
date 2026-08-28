package com.nomina.procesador.model;

import java.time.LocalDateTime;

import jakarta.persistence.*;
import lombok.Data;

@Entity
@Table(name = "nomina_errores")
@Data
public class NominaErrores {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "error_id")
    private Long errorId;

    @Column(name = "nomina_key")
    private Long nominaKey;

    @Column(name = "archivo_origen")
    private String archivoOrigen;

    @Column(name = "descripcion_error")
    private String descripcionError;

    @Column(name = "fecha_error")
    private LocalDateTime fechaError = LocalDateTime.now();
}