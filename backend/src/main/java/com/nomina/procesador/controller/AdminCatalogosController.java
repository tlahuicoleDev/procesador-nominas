package com.nomina.procesador.controller;

import com.nomina.procesador.model.Cct;
import com.nomina.procesador.model.DeduccionesSegmento;
import com.nomina.procesador.model.PercepcionSegmento;
import com.nomina.procesador.model.TipoNomina;
import com.nomina.procesador.repository.CctRepository;
import com.nomina.procesador.repository.DeduccionRepository;
import com.nomina.procesador.repository.PercepcionSegmentoRepository;
import com.nomina.procesador.repository.TipoNominaRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/admin/catalogos")
@CrossOrigin(origins = "*")
@PreAuthorize("hasRole('ADMIN')")
public class AdminCatalogosController {

    private final TipoNominaRepository tipoNominaRepository;
    private final CctRepository cctRepository;
    private final PercepcionSegmentoRepository percepcionRepository;
    private final DeduccionRepository deduccionRepository;

    public AdminCatalogosController(TipoNominaRepository tipoNominaRepository,
                                   CctRepository cctRepository,
                                   PercepcionSegmentoRepository percepcionRepository,
                                   DeduccionRepository deduccionRepository) {
        this.tipoNominaRepository = tipoNominaRepository;
        this.cctRepository = cctRepository;
        this.percepcionRepository = percepcionRepository;
        this.deduccionRepository = deduccionRepository;
    }

    // ---------- Tipos de nómina ----------
    @GetMapping("/tipos-nomina")
    public List<TipoNomina> listarTipos() {
        return tipoNominaRepository.findAll();
    }

    @PostMapping("/tipos-nomina")
    public TipoNomina crearTipo(@RequestBody TipoNomina t) {
        t.setTipoNominaKey(null);
        return tipoNominaRepository.save(t);
    }

    @PutMapping("/tipos-nomina/{id}")
    public ResponseEntity<TipoNomina> actualizarTipo(@PathVariable Long id, @RequestBody TipoNomina t) {
        return tipoNominaRepository.findById(id).map(existing -> {
            t.setTipoNominaKey(id);
            return ResponseEntity.ok(tipoNominaRepository.save(t));
        }).orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/tipos-nomina/{id}")
    public ResponseEntity<?> eliminarTipo(@PathVariable Long id) {
        if (!tipoNominaRepository.existsById(id)) return ResponseEntity.notFound().build();
        tipoNominaRepository.deleteById(id);
        return ResponseEntity.ok("Eliminado");
    }

    // ---------- CCT ----------
    @GetMapping("/cct")
    public List<Cct> listarCct() {
        return cctRepository.findAll();
    }

    @PostMapping("/cct")
    public Cct crearCct(@RequestBody Cct c) {
        c.setId(null);
        return cctRepository.save(c);
    }

    @PutMapping("/cct/{id}")
    public ResponseEntity<Cct> actualizarCct(@PathVariable Long id, @RequestBody Cct c) {
        return cctRepository.findById(id).map(existing -> {
            c.setId(id);
            return ResponseEntity.ok(cctRepository.save(c));
        }).orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/cct/{id}")
    public ResponseEntity<?> eliminarCct(@PathVariable Long id) {
        if (!cctRepository.existsById(id)) return ResponseEntity.notFound().build();
        cctRepository.deleteById(id);
        return ResponseEntity.ok("Eliminado");
    }

    // ---------- Percepciones ----------
    @GetMapping("/percepciones")
    public List<PercepcionSegmento> listarPercepciones() {
        return percepcionRepository.findAll();
    }

    @PostMapping("/percepciones")
    public PercepcionSegmento crearPercepcion(@RequestBody PercepcionSegmento p) {
        p.setId(null);
        return percepcionRepository.save(p);
    }

    @PutMapping("/percepciones/{id}")
    public ResponseEntity<PercepcionSegmento> actualizarPercepcion(@PathVariable Long id, @RequestBody PercepcionSegmento p) {
        return percepcionRepository.findById(id).map(existing -> {
            p.setId(id);
            return ResponseEntity.ok(percepcionRepository.save(p));
        }).orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/percepciones/{id}")
    public ResponseEntity<?> eliminarPercepcion(@PathVariable Long id) {
        if (!percepcionRepository.existsById(id)) return ResponseEntity.notFound().build();
        percepcionRepository.deleteById(id);
        return ResponseEntity.ok("Eliminado");
    }

    // ---------- Deducciones ----------
    @GetMapping("/deducciones")
    public List<DeduccionesSegmento> listarDeducciones() {
        return deduccionRepository.findAll();
    }

    @PostMapping("/deducciones")
    public DeduccionesSegmento crearDeduccion(@RequestBody DeduccionesSegmento d) {
        d.setId(null);
        return deduccionRepository.save(d);
    }

    @PutMapping("/deducciones/{id}")
    public ResponseEntity<DeduccionesSegmento> actualizarDeduccion(@PathVariable Long id, @RequestBody DeduccionesSegmento d) {
        return deduccionRepository.findById(id).map(existing -> {
            d.setId(id);
            return ResponseEntity.ok(deduccionRepository.save(d));
        }).orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/deducciones/{id}")
    public ResponseEntity<?> eliminarDeduccion(@PathVariable Long id) {
        if (!deduccionRepository.existsById(id)) return ResponseEntity.notFound().build();
        deduccionRepository.deleteById(id);
        return ResponseEntity.ok("Eliminado");
    }
}