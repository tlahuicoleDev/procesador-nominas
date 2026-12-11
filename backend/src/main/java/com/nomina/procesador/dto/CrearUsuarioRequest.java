package com.nomina.procesador.dto;

import lombok.Data;

@Data
public class CrearUsuarioRequest {
    private String username;
    private String password;
    private String nombreCompleto;
    private String rol; // ADMIN | CARGA | CONSULTA
}