package com.nomina.procesador.service;

import com.nomina.procesador.dto.RegistroNominaDTO;
import com.nomina.procesador.model.*;
import com.nomina.procesador.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.*;

@Service
public class MotorProcesamientoService {

    @Autowired
    private ProcesadorExcelService procesadorExcelService;

    @Autowired
    private NominaEncRepository nominaEncRepository;

    @Autowired
    private NominaDetRepository nominaDetRepository;

    @Autowired
    private PercepcionSegmentoRepository percepcionRepository;

    @Autowired
    private CctRepository cctRepository;

    @Autowired
    private TipoNominaRepository tipoNominaRepository;

    @Autowired
    private DeduccionRepository deduccionRepository;

    // Mapa de agrupación
    private static final Map<String, String> MAPA_AGRUPACION = new HashMap<>();
    static {
        MAPA_AGRUPACION.put("A", "CONFIANZA ESTATAL");
        MAPA_AGRUPACION.put("C", "CONFIANZA ESTATAL");
        MAPA_AGRUPACION.put("S", "COMISIONADOS");
        MAPA_AGRUPACION.put("F", "ESTATAL");
        MAPA_AGRUPACION.put("E", "IMSS");
        MAPA_AGRUPACION.put("H", "HONORARIOS");
        MAPA_AGRUPACION.put("J", "JUBILADOS");
    }

    public void procesarArchivoYGuardar(MultipartFile file, int anio, int quincena, String archivoOrigen) throws Exception {
        String extraordinaria = "N";
        if (archivoOrigen != null && archivoOrigen.toUpperCase().endsWith("_E")) {
            extraordinaria = "S";
        }

        List<RegistroNominaDTO> registros = procesadorExcelService.procesarArchivo(file);

        Map<String, List<RegistroNominaDTO>> agrupado = new HashMap<>();
        for (RegistroNominaDTO reg : registros) {
            String grupo = MAPA_AGRUPACION.getOrDefault(reg.getCvetpl(), "OTROS");
            agrupado.computeIfAbsent(grupo, k -> new ArrayList<>()).add(reg);
        }

        for (Map.Entry<String, List<RegistroNominaDTO>> entry : agrupado.entrySet()) {
            String grupo = entry.getKey();
            List<RegistroNominaDTO> regs = entry.getValue();

            // Obtener el TipoNomina real (puede ser H, A+C, etc.)
            TipoNomina tipo = tipoNominaRepository.findByCveTipo(regs.get(0).getCvetpl()).orElse(null);
            if (tipo == null) continue;

            String descripcionNomina = "NOMINA " + tipo.getDescTipoNom() + " QNA " + quincena;

            NominaEnc enc = new NominaEnc();
            enc.setDescripcionNomina(descripcionNomina);
            enc.setAnio(anio);
            enc.setQuincena(quincena);
            enc.setExtraordinaria(extraordinaria);
            enc.setCveTiposNomina(obtenerCVETipos(regs));
            enc.setArchivoOrigen(archivoOrigen);
            enc.setFechaProcesamiento(LocalDateTime.now());
            enc.setEstatus("P");
            enc = nominaEncRepository.save(enc);

            // Procesar percepciones (CARGOS)
            int partida = 1;
            BigDecimal totalCargos = BigDecimal.ZERO;
            Map<String, BigDecimal> mapaPercepciones = new LinkedHashMap<>();

            for (RegistroNominaDTO reg : regs) {
                if ("P".equals(reg.getTipoConceptoFinal())) {
                    Optional<Cct> cctOpt = cctRepository.findByCveCct(reg.getCct());
                    if (cctOpt.isEmpty()) continue;

                    Optional<PercepcionSegmento> perOpt = percepcionRepository.findByCveConcepto(reg.getCvecon());
                    if (perOpt.isEmpty()) continue;

                    Cct cct = cctOpt.get();
                    PercepcionSegmento per = perOpt.get();

                    String clave = construirClavePercepcion(cct, per, reg);
                    String cuenta = per.getSeg05();

                    BigDecimal importe = BigDecimal.valueOf(reg.getImporteFinal());
                    String key = clave + "|" + cuenta;
                    mapaPercepciones.merge(key, importe, BigDecimal::add);
                }
            }

            List<Map.Entry<String, BigDecimal>> listaPercepciones = new ArrayList<>(mapaPercepciones.entrySet());
            listaPercepciones.sort((a, b) -> b.getValue().compareTo(a.getValue()));

            for (Map.Entry<String, BigDecimal> e : listaPercepciones) {
                String[] partes = e.getKey().split("\\|");
                String clave = partes[0];
                String cuenta = partes[1];

                NominaDet det = new NominaDet();
                det.setNominaEnc(enc);
                det.setPartida(partida++);
                det.setCtaCtble(cuenta);
                det.setAuxiliar("");
                det.setCffOrigen("F26");
                det.setCffDestino("F26");
                det.setClavePresupuestal(clave);
                det.setDescripcion(descripcionNomina);
                det.setCargos(e.getValue());
                det.setAbonos(BigDecimal.ZERO);
                nominaDetRepository.save(det);

                totalCargos = totalCargos.add(e.getValue());
            }

            // Procesar deducciones (ABONOS)
            BigDecimal totalAbonos = BigDecimal.ZERO;
            Map<String, BigDecimal> mapaDeducciones = new LinkedHashMap<>();

            for (RegistroNominaDTO reg : regs) {
                if ("D".equals(reg.getTipoConceptoFinal())) {
                    Optional<DeduccionesSegmento> dedOpt = deduccionRepository.findByCveConcepto(reg.getCvecon());
                    if (dedOpt.isEmpty()) continue;

                    DeduccionesSegmento ded = dedOpt.get();

                    String cuenta = ded.getCtaCtble();
                    String auxiliar = ded.getAuxiliar();

                    BigDecimal importe = BigDecimal.valueOf(reg.getImporteFinal());
                    String key = cuenta + "|" + auxiliar;
                    mapaDeducciones.merge(key, importe, BigDecimal::add);
                }
            }

            List<Map.Entry<String, BigDecimal>> listaDeducciones = new ArrayList<>(mapaDeducciones.entrySet());
            listaDeducciones.sort((a, b) -> a.getValue().compareTo(b.getValue()));

            for (Map.Entry<String, BigDecimal> e : listaDeducciones) {
                String[] partes = e.getKey().split("\\|");
                String cuenta = partes[0];
                String auxiliar = partes.length > 1 ? partes[1] : "";

                NominaDet det = new NominaDet();
                det.setNominaEnc(enc);
                det.setPartida(partida++);
                det.setCtaCtble(cuenta);
                det.setAuxiliar(auxiliar);
                det.setCffOrigen("F26");
                det.setCffDestino("F26");
                det.setClavePresupuestal("");
                det.setDescripcion(descripcionNomina);
                det.setCargos(BigDecimal.ZERO);
                det.setAbonos(e.getValue());
                nominaDetRepository.save(det);

                totalAbonos = totalAbonos.add(e.getValue());
            }

            // Insertar registro de compensación
            BigDecimal diferencia = totalCargos.subtract(totalAbonos);
            if (diferencia.compareTo(BigDecimal.ZERO) != 0) {
                NominaDet detComp = new NominaDet();
                detComp.setNominaEnc(enc);
                detComp.setPartida(partida++);
                detComp.setCtaCtble(tipo.getCtaCxp());
                detComp.setAuxiliar("H".equals(tipo.getCveTipo()) ? "" : "USE920605ID6");
                detComp.setCffOrigen("F26");
                detComp.setCffDestino("F26");
                detComp.setClavePresupuestal("");
                detComp.setDescripcion(descripcionNomina);
                detComp.setCargos(BigDecimal.ZERO);
                detComp.setAbonos(diferencia);
                nominaDetRepository.save(detComp);
            }
        }
    }

    private String construirClavePercepcion(Cct cct, PercepcionSegmento per, RegistroNominaDTO reg) {
        TipoNomina tipo = tipoNominaRepository.findByCveTipo(reg.getCvetpl()).orElse(null);
        String tipoFf = tipo != null ? tipo.getTipoff() : "16";
        String cff = tipo != null ? tipo.getCff() : "F26";

        StringBuilder clave = new StringBuilder();

        clave.append(cct.getNue()).append(".");
        clave.append(cct.getNup()).append(".");
        clave.append(cct.getSeg01()).append(".");
        clave.append(per.getSeg02()).append(".");
        clave.append(per.getSeg03()).append(".");
        clave.append(tipoFf).append(".");
        clave.append(cff).append(".");
        clave.append(cct.getSeg04()).append(".");
        clave.append(cct.getSeg05()).append(".");
        clave.append(cct.getSeg06()).append(".");
        clave.append(cct.getSeg07()).append(".");
        clave.append(cct.getSeg08()).append(".");
        clave.append(cct.getSeg09()).append(".");

        // Eliminar el último punto si existe
        if (clave.toString().endsWith(".")) {
            clave.deleteCharAt(clave.length() - 1);
        }

        return clave.toString();
    }

    private String obtenerCVETipos(List<RegistroNominaDTO> regs) {
        return regs.stream()
                .map(RegistroNominaDTO::getCvetpl)
                .distinct()
                .reduce((a, b) -> a + "," + b)
                .orElse("");
    }
}