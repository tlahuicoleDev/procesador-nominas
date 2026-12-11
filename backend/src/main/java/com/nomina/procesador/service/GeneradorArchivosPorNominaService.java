package com.nomina.procesador.service;

import com.nomina.procesador.model.NominaDet;
import com.nomina.procesador.model.NominaEnc;
import com.nomina.procesador.repository.NominaDetRepository;
import com.nomina.procesador.repository.NominaEncRepository;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.stereotype.Service;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.*;

@Service
public class GeneradorArchivosPorNominaService {

    private final NominaEncRepository nominaEncRepository;
    private final NominaDetRepository nominaDetRepository;

    public GeneradorArchivosPorNominaService(NominaEncRepository nominaEncRepository, NominaDetRepository nominaDetRepository) {
        this.nominaEncRepository = nominaEncRepository;
        this.nominaDetRepository = nominaDetRepository;
    }

    public Map<String, byte[]> generarArchivosPorNomina() throws IOException {
        Map<String, byte[]> archivosGenerados = new HashMap<>();

        // Obtener todas las nóminas procesadas
        List<NominaEnc> nominas = nominaEncRepository.findAll();

        // Para cada nómina, generar un archivo Excel
        for (NominaEnc nomina : nominas) {
            // Obtener los detalles de esa nómina (usando NominaDetRepository)
            List<NominaDet> detalles = nominaDetRepository.findByNominaEnc(nomina);

            // Generar el Excel
            byte[] excelBytes = crearExcel(detalles);

            // Nombre del archivo: descripcion_nomina + .xlsx
            String nombreArchivo = nomina.getDescripcionNomina().replace(" ", "_") + ".xlsx";
            archivosGenerados.put(nombreArchivo, excelBytes);
        }

        return archivosGenerados;
    }

    private byte[] crearExcel(List<NominaDet> detalles) throws IOException {
        try (Workbook workbook = new XSSFWorkbook();
             ByteArrayOutputStream outputStream = new ByteArrayOutputStream()) {

            Sheet sheet = workbook.createSheet("Datos");

            // No llevan encabezado, solo datos
            int rowNum = 0;
            for (NominaDet detalle : detalles) {
                Row row = sheet.createRow(rowNum++);
                row.createCell(0).setCellValue(detalle.getPartida());
                row.createCell(1).setCellValue(detalle.getCtaCtble());
                row.createCell(2).setCellValue(detalle.getAuxiliar());
                row.createCell(3).setCellValue(detalle.getCffOrigen());
                row.createCell(4).setCellValue(detalle.getCffDestino());
                row.createCell(5).setCellValue(detalle.getClavePresupuestal());
                row.createCell(6).setCellValue(detalle.getDescripcion());
                row.createCell(7).setCellValue(detalle.getCargos() != null ? detalle.getCargos().doubleValue() : 0.0);
                row.createCell(8).setCellValue(detalle.getAbonos() != null ? detalle.getAbonos().doubleValue() : 0.0);
            }

            // Ajustar ancho de columnas
            for (int i = 0; i < 9; i++) {
                sheet.autoSizeColumn(i);
            }

            workbook.write(outputStream);
            return outputStream.toByteArray();
        }
    }


    public Map<String, byte[]> generarArchivosPorQuincena(int anio, int quincena) throws IOException {
        Map<String, byte[]> archivosGenerados = new HashMap<>();

        List<NominaEnc> nominas = nominaEncRepository.findByAnioAndQuincena(anio, quincena);

        for (NominaEnc nomina : nominas) {
            List<NominaDet> detalles = nominaDetRepository.findByNominaEnc(nomina);

            byte[] excelBytes = crearExcel(detalles);

            String nombreArchivo = nomina.getDescripcionNomina().replace(" ", "_") + ".xlsx";
            archivosGenerados.put(nombreArchivo, excelBytes);
        }

        return archivosGenerados;
    }
}