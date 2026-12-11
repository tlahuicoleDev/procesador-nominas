package com.nomina.procesador.model;

import jakarta.persistence.*;
import lombok.Data;

import java.time.LocalDateTime;

@Entity
@Table(name = "auditoria_actividades")
@Data
public class AuditoriaActividad {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Long id;

    @Column(name = "usuario_id")
    private Long usuarioId;

    @Column(name = "username", length = 50)
    private String username;

    @Column(name = "accion", length = 30)
    private String accion; // CARGA_NOMINA, DESCARGA_NOMINA

    @Column(name = "nomina_key")
    private Long nominaKey;

    @Column(name = "archivo", length = 255)
    private String archivo;

    @Column(name = "ip", length = 45)
    private String ip;

    @Column(name = "fecha_hora")
    private LocalDateTime fechaHora = LocalDateTime.now();
}