package com.nomina.procesador.dto;

import lombok.Data;

@Data
public class LineaArchivoFinalDTO {
    private int consecutivo;       // Columna A
    private String cuenta;         // Columna B
    private String auxiliar;       // Columna C
    private String cffOrigen;      // Columna D
    private String cffDestino;     // Columna E
    private String clavePresupuestal2026; // Columna F (Transformada)
    private String descripcion;    // Columna G
    private double cargo;          // Columna H
    private double abono;          // Columna I
}