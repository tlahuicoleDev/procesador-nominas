package com.nomina.procesador.model;

import jakarta.persistence.*;
import lombok.Data;

import java.time.LocalDateTime;

@Entity
@Table(name = "auditoria_accesos")
@Data
public class AuditoriaAcceso {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Long id;

    @Column(name = "usuario_id")
    private Long usuarioId;

    @Column(name = "username", length = 50)
    private String username;

    @Column(name = "accion", length = 30)
    private String accion; // LOGIN, LOGIN_FALLIDO, LOGOUT

    @Column(name = "ip", length = 45)
    private String ip;

    @Column(name = "fecha_hora")
    private LocalDateTime fechaHora = LocalDateTime.now();
}