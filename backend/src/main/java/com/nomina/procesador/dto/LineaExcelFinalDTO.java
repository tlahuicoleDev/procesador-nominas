package com.nomina.procesador.dto;

import lombok.Data;

@Data
public class LineaExcelFinalDTO {
    private int partida;
    private String cuenta;
    private String auxiliar;
    private String cffOrigen;
    private String cffDestino;
    private String clavePresupuestal; // Estructura 2026
    private String descripcionDetallada;
    private double cargo;
    private double abono;
}