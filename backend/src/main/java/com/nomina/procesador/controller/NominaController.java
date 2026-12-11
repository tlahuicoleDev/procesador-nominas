package com.nomina.procesador.controller;

import com.nomina.procesador.service.GeneradorArchivosPorNominaService;
import com.nomina.procesador.service.MotorProcesamientoService;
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

    private final GeneradorArchivosPorNominaService generadorArchivosService;
    private final MotorProcesamientoService motorProcesamientoService;

    public NominaController( GeneradorArchivosPorNominaService generadorArchivosService
            , MotorProcesamientoService motorProcesamientoService) {
        this.generadorArchivosService = generadorArchivosService;
        this.motorProcesamientoService = motorProcesamientoService;
    }
   
    @PostMapping("/procesar-y-guardar")
    public ResponseEntity<List<Map<String, Object>>> procesarYGuardar(
        @RequestParam("file") MultipartFile file,
        @RequestParam("anio") int anio,
        @RequestParam("quincena") int quincena,
        @RequestParam("tipoNomina") String tipoNomina) { // "O" o "E"
        try {
            String nombreArchivo = file.getOriginalFilename();
            String extraordinaria = "E".equals(tipoNomina) ? "S" : "N"; // Convertir a "S"/"N"
            List<Map<String, Object>> resumen = motorProcesamientoService.procesarArchivoYGuardar(
                file, anio, quincena, nombreArchivo, extraordinaria
            );
            return ResponseEntity.ok(resumen);
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(500).body(null);
        }
    }

    @PostMapping("/descargar-archivos")
    public ResponseEntity<byte[]> descargarArchivos() {
        try {
            Map<String, byte[]> archivos = generadorArchivosService.generarArchivosPorNomina();
            
            // Crear ZIP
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

    @GetMapping("/consultar-por-quincena")
    public ResponseEntity<List<Map<String, Object>>> consultarPorQuincena(
            @RequestParam("anio") int anio,
            @RequestParam("quincena") int quincena) {
        try {
            List<Map<String, Object>> nominas = motorProcesamientoService.consultarNominasPorQuincena(anio, quincena);
            return ResponseEntity.ok(nominas);
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(500).body(null);
        }
    }

    @PostMapping("/descargar-por-quincena")
    public ResponseEntity<byte[]> descargarPorQuincena(
            @RequestParam("anio") int anio,
            @RequestParam("quincena") int quincena) {
        try {
            Map<String, byte[]> archivos = generadorArchivosService.generarArchivosPorQuincena(anio, quincena);
            
            ByteArrayOutputStream baos = new ByteArrayOutputStream();
            try (java.util.zip.ZipOutputStream zos = new java.util.zip.ZipOutputStream(baos)) {
                for (Map.Entry<String, byte[]> entry : archivos.entrySet()) {
                    zos.putNextEntry(new java.util.zip.ZipEntry(entry.getKey()));
                    zos.write(entry.getValue());
                    zos.closeEntry();
                }
            }
            
            return ResponseEntity.ok()
                    .header("Content-Disposition", "attachment; filename=archivos_nomina_qna" + quincena + ".zip")
                    .header("Content-Type", "application/zip")
                    .body(baos.toByteArray());
        } catch (IOException e) {
            e.printStackTrace();
            return ResponseEntity.status(500).body(null);
        }
    }
}