package com.nomina.procesador.service;

import com.nomina.procesador.dto.LineaArchivoFinalDTO;
import com.nomina.procesador.dto.RegistroNominaDTO;
import com.nomina.procesador.dto.ResumenNominaDTO;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.stereotype.Service;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.HashMap;

@Service
public class GeneradorArchivosPorNominaService {

    // Mapa de tipos de nómina que se agrupan (la regla de negocio)
    private static final Map<String, String> MAPA_AGRUPACION = new HashMap<>();
    static {
        MAPA_AGRUPACION.put("A", "CONFIANZA_ESTATAL");
        MAPA_AGRUPACION.put("C", "CONFIANZA_ESTATAL");
        MAPA_AGRUPACION.put("S", "COMISIONADOS");
        MAPA_AGRUPACION.put("F", "ESTATAL"); // 91 y 92 se agrupan aquí
        MAPA_AGRUPACION.put("E", "IMSS");
        MAPA_AGRUPACION.put("H", "HONORARIOS");
        MAPA_AGRUPACION.put("J", "JUBILADOS");
    }

    public Map<String, byte[]> generarArchivosPorNomina(List<ResumenNominaDTO> resumenGeneral) throws IOException {
        Map<String, byte[]> archivosGenerados = new HashMap<>();

        // Agrupamos los registros según la regla de negocio
        Map<String, List<LineaArchivoFinalDTO>> archivosAgrupados = new HashMap<>();

        for (ResumenNominaDTO resumen : resumenGeneral) {
            // Determinamos a qué grupo pertenece
            String grupo = MAPA_AGRUPACION.getOrDefault(resumen.getCveTipo(), "OTROS");
            
            // Si no existe la lista para este grupo, la creamos
            archivosAgrupados.computeIfAbsent(grupo, k -> new ArrayList<>());

            // Convertimos cada registro al formato de línea final
            int consecutivo = 0;
            for (RegistroNominaDTO registro : resumen.getDetalle()) {
                consecutivo++;
                LineaArchivoFinalDTO linea = new LineaArchivoFinalDTO();
                linea.setConsecutivo(consecutivo);
                linea.setCuenta(registro.getCvecon()); // Aquí iría la cuenta contable real (viene del catálogo)
                linea.setAuxiliar(registro.getCct());  // Aquí iría el auxiliar (RFC, etc.)
                linea.setCffOrigen(registro.getPagaFone());
                linea.setCffDestino(registro.getPagaFone());
                linea.setClavePresupuestal2026(registro.getCvecon()); // Aquí se generará la clave 2026
                linea.setDescripcion(resumen.getTipoNomina());
                linea.setCargo("P".equals(registro.getTipoConceptoFinal()) ? registro.getImporteFinal() : 0);
                linea.setAbono("D".equals(registro.getTipoConceptoFinal()) ? registro.getImporteFinal() : 0);
                
                archivosAgrupados.get(grupo).add(linea);
            }
        }

        // Ahora generamos un Excel por cada grupo
        for (Map.Entry<String, List<LineaArchivoFinalDTO>> entry : archivosAgrupados.entrySet()) {
            String nombreArchivo = entry.getKey();
            List<LineaArchivoFinalDTO> lineas = entry.getValue();
            
            byte[] excelBytes = crearExcel(lineas);
            archivosGenerados.put(nombreArchivo + ".xlsx", excelBytes);
        }

        return archivosGenerados;
    }

    private byte[] crearExcel(List<LineaArchivoFinalDTO> lineas) throws IOException {
        try (Workbook workbook = new XSSFWorkbook();
             ByteArrayOutputStream outputStream = new ByteArrayOutputStream()) {

            Sheet sheet = workbook.createSheet("Datos");

            // No llevan encabezado, así que empezamos a escribir directamente
            int rowNum = 0;
            for (LineaArchivoFinalDTO linea : lineas) {
                Row row = sheet.createRow(rowNum++);
                row.createCell(0).setCellValue(linea.getConsecutivo());
                row.createCell(1).setCellValue(linea.getCuenta());
                row.createCell(2).setCellValue(linea.getAuxiliar());
                row.createCell(3).setCellValue(linea.getCffOrigen());
                row.createCell(4).setCellValue(linea.getCffDestino());
                row.createCell(5).setCellValue(linea.getClavePresupuestal2026());
                row.createCell(6).setCellValue(linea.getDescripcion());
                row.createCell(7).setCellValue(linea.getCargo());
                row.createCell(8).setCellValue(linea.getAbono());
            }

            // Ajustar ancho de columnas
            for (int i = 0; i < 9; i++) {
                sheet.autoSizeColumn(i);
            }

            workbook.write(outputStream);
            return outputStream.toByteArray();
        }
    }
}