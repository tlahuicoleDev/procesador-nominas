package com.nomina.procesador.service;

import com.nomina.procesador.dto.LineaExcelFinalDTO;
import com.nomina.procesador.dto.RegistroNominaDTO;
import com.nomina.procesador.dto.ResumenNominaDTO;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.stereotype.Service;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

@Service
public class GeneradorExcelService {

    public byte[] generarExcelFinal(List<ResumenNominaDTO> resumenGeneral) throws IOException {
        try (Workbook workbook = new XSSFWorkbook();
             ByteArrayOutputStream outputStream = new ByteArrayOutputStream()) {

            Sheet sheet = workbook.createSheet("Pólizas Contables");

            // --- Crear Encabezados ---
            String[] columnas = {"PARTIDA", "CUENTA", "AUXILIAR", "CFF ORIGEN", "CFF DESTINO", 
                                 "CLAVE PRESUPUESTAL", "DESCRIPCION DETALLADA", "CARGOS", "ABONOS"};
            
            Row headerRow = sheet.createRow(0);
            CellStyle headerStyle = workbook.createCellStyle();
            Font headerFont = workbook.createFont();
            headerFont.setBold(true);
            headerFont.setColor(IndexedColors.WHITE.getIndex());
            headerStyle.setFont(headerFont);
            headerStyle.setFillForegroundColor(IndexedColors.DARK_BLUE.getIndex());
            headerStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);

            for (int i = 0; i < columnas.length; i++) {
                Cell cell = headerRow.createCell(i);
                cell.setCellValue(columnas[i]);
                cell.setCellStyle(headerStyle);
            }

            // --- Llenar datos ---
            int rowNum = 1;
            int partida = 0;

            // Aquí haremos una simulación. En la vida real, cruzarías con tus catálogos.
            // Por ahora, generaremos líneas de ejemplo basadas en los datos del resumen.
            for (ResumenNominaDTO resumen : resumenGeneral) {
                for (RegistroNominaDTO reg : resumen.getDetalle()) {
                    partida++;
                    Row row = sheet.createRow(rowNum++);
                    
                    // Lógica de ejemplo para construir la clave presupuestal 2026.
                    // En la Lección 6 haremos el cruce real con CCT y Percepciones.
                    String clavePptal2026 = construirClavePresupuestal2026(reg);

                    LineaExcelFinalDTO linea = new LineaExcelFinalDTO();
                    linea.setPartida(partida);
                    linea.setCuenta("CUENTA_" + reg.getCvecon()); // Placeholder
                    linea.setAuxiliar("AUX_" + reg.getCct());     // Placeholder
                    linea.setCffOrigen("F26");
                    linea.setCffDestino("F26");
                    linea.setClavePresupuestal(clavePptal2026);
                    linea.setDescripcionDetallada("Pago " + resumen.getTipoNomina() + " - " + reg.getCvecon());
                    
                    if ("P".equals(reg.getTipoConceptoFinal())) {
                        linea.setCargo(reg.getImporteFinal());
                        linea.setAbono(0);
                    } else {
                        linea.setCargo(0);
                        linea.setAbono(reg.getImporteFinal());
                    }

                    // Escribir en la celda
                    row.createCell(0).setCellValue(linea.getPartida());
                    row.createCell(1).setCellValue(linea.getCuenta());
                    row.createCell(2).setCellValue(linea.getAuxiliar());
                    row.createCell(3).setCellValue(linea.getCffOrigen());
                    row.createCell(4).setCellValue(linea.getCffDestino());
                    row.createCell(5).setCellValue(linea.getClavePresupuestal());
                    row.createCell(6).setCellValue(linea.getDescripcionDetallada());
                    row.createCell(7).setCellValue(linea.getCargo());
                    row.createCell(8).setCellValue(linea.getAbono());
                }
            }

            // Ajustar ancho de columnas automáticamente
            for (int i = 0; i < columnas.length; i++) {
                sheet.autoSizeColumn(i);
            }

            workbook.write(outputStream);
            return outputStream.toByteArray();
        }
    }

    // Método auxiliar para simular la clave 2026 (Ejemplo: 2026-22AGS0001B-F26-027)
    // En la Lección 6 haremos esto con datos reales de tus catálogos.
    private String construirClavePresupuestal2026(RegistroNominaDTO reg) {
        // Formato hipotético 2026: AÑO-CCT-CFF-CONCEPTO
        return "2026-" + reg.getCct() + "-F26-" + reg.getCvecon();
    }
}