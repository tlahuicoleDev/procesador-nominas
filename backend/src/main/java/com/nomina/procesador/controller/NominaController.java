package com.nomina.procesador.controller;

import com.nomina.procesador.dto.RegistroNominaDTO;
import com.nomina.procesador.dto.ResumenNominaDTO;
import com.nomina.procesador.service.GeneradorArchivosPorNominaService;
import com.nomina.procesador.service.MotorProcesamientoService;
import com.nomina.procesador.service.ProcesadorExcelService;
import com.nomina.procesador.service.ProcesamientoService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/nomina")
@CrossOrigin(origins = "*")
public class NominaController {

    @Autowired
    private ProcesadorExcelService procesadorExcelService;

    @Autowired
    private ProcesamientoService procesamientoService;

    @Autowired
    private GeneradorArchivosPorNominaService generadorArchivosService;

    @Autowired
    private MotorProcesamientoService motorProcesamientoService;

    @PostMapping("/procesar")
    public ResponseEntity<List<ResumenNominaDTO>> procesarArchivo(@RequestParam("file") MultipartFile file) {
        try {
            // Paso 1: Leer y transformar el Excel
            List<RegistroNominaDTO> registros = procesadorExcelService.procesarArchivo(file);
            
            // Paso 2: Procesar los registros (agrupar y calcular totales)
            List<ResumenNominaDTO> resumen = procesamientoService.procesarRegistros(registros);
            
            return ResponseEntity.ok(resumen);
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(500).body(null);
        }
    }

     @PostMapping("/procesar-y-guardar")
    public ResponseEntity<String> procesarYGuardar(@RequestParam("file") MultipartFile file,
                                                   @RequestParam("anio") int anio,
                                                   @RequestParam("quincena") int quincena) {
        try {
            String nombreArchivo = file.getOriginalFilename();
            motorProcesamientoService.procesarArchivoYGuardar(file, anio, quincena, nombreArchivo);
            return ResponseEntity.ok("Nómina procesada y guardada correctamente");
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(500).body("Error al procesar: " + e.getMessage());
        }
    }

     @PostMapping("/descargar-archivos")
    public ResponseEntity<byte[]> descargarArchivos(@RequestBody List<ResumenNominaDTO> resumen) {
        try {
            Map<String, byte[]> archivos = generadorArchivosService.generarArchivosPorNomina(resumen);
            
            // Crear un ZIP en memoria con todos los archivos
            ByteArrayOutputStream baos = new ByteArrayOutputStream();
            try (java.util.zip.ZipOutputStream zos = new java.util.zip.ZipOutputStream(baos)) {
                for (Map.Entry<String, byte[]> entry : archivos.entrySet()) {
                    zos.putNextEntry(new java.util.zip.ZipEntry(entry.getKey()));
                    zos.write(entry.getValue());
                    zos.closeEntry();
                }
            }
            
            return ResponseEntity.ok()
                    .header("Content-Disposition", "attachment; filename=archivos_nomina.zip")
                    .header("Content-Type", "application/zip")
                    .body(baos.toByteArray());
        } catch (IOException e) {
            e.printStackTrace();
            return ResponseEntity.status(500).body(null);
        }
    }
}