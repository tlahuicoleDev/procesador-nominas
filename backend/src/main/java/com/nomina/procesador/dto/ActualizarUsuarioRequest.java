package com.nomina.procesador.dto;

import lombok.Data;

@Data
public class ActualizarUsuarioRequest {
    private String username;
    private String nombreCompleto;
    private String rol;
    private Boolean activo;
}