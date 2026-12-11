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

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Service
public class MotorProcesamientoService {

    private static final Logger logger = LoggerFactory.getLogger(MotorProcesamientoService.class);
    private final Set<String> erroresRegistrados = new HashSet<>();

    private final ProcesadorExcelService procesadorExcelService;
    private final NominaEncRepository nominaEncRepository;
    private final NominaDetRepository nominaDetRepository;
    private final NominaErrorRepository nominaErrorRepository;
    private final PercepcionSegmentoRepository percepcionRepository;
    private final CctRepository cctRepository;
    private final TipoNominaRepository tipoNominaRepository;
    private final DeduccionRepository deduccionRepository;

    public MotorProcesamientoService(ProcesadorExcelService procesadorExcelService,
                                    NominaEncRepository nominaEncRepository,
                                    NominaDetRepository nominaDetRepository,
                                    NominaErrorRepository nominaErrorRepository,
                                    PercepcionSegmentoRepository percepcionRepository,
                                    CctRepository cctRepository,
                                    TipoNominaRepository tipoNominaRepository,
                                    DeduccionRepository deduccionRepository) {
        this.procesadorExcelService = procesadorExcelService;
        this.nominaEncRepository = nominaEncRepository;
        this.nominaDetRepository = nominaDetRepository;
        this.nominaErrorRepository = nominaErrorRepository;
        this.percepcionRepository = percepcionRepository;
        this.cctRepository = cctRepository;
        this.tipoNominaRepository = tipoNominaRepository;
        this.deduccionRepository = deduccionRepository;
    }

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

    public List<Map<String, Object>> procesarArchivoYGuardar(
        MultipartFile file, int anio, int quincena, String archivoOrigen, String extraordinaria) throws Exception {
        
        List<RegistroNominaDTO> registros = procesadorExcelService.procesarArchivo(file);

        Map<String, List<RegistroNominaDTO>> agrupado = new HashMap<>();
        for (RegistroNominaDTO reg : registros) {
            String grupo = MAPA_AGRUPACION.getOrDefault(reg.getCvetpl(), "OTROS");
            agrupado.computeIfAbsent(grupo, k -> new ArrayList<>()).add(reg);
        }

        List<Map<String, Object>> resumenFinal = new ArrayList<>();

        for (Map.Entry<String, List<RegistroNominaDTO>> entry : agrupado.entrySet()) {
            String grupo = entry.getKey();
            List<RegistroNominaDTO> regs = entry.getValue();

            try {
                TipoNomina tipo = null;
                for (RegistroNominaDTO reg : regs) {
                    Optional<TipoNomina> tipoOpt = tipoNominaRepository.findByCodPagoExcel(reg.getCodPago());
                    if (tipoOpt.isPresent()) {
                        tipo = tipoOpt.get();
                        break;
                    }
                }

                // Si no encontramos el tipo (por ejemplo, si no hay registros con codPago), usamos uno genérico
                if (tipo == null) {
                    // Si no se encuentra, usamos un tipo genérico
                    tipo = new TipoNomina();
                    tipo.setDescTipoNom(grupo);
                    tipo.setCtaCxp("2.1.1.1.10.1002"); // Valor por defecto
                    tipo.setCveTipo(grupo);
                    tipo.setTipoff("16");
                    tipo.setCff("F26");
                }

                String descripcionNomina = null;
                if ("S".equals(extraordinaria)) {
                   descripcionNomina = "NOMINA EXTRAORDINARIA " + tipo.getDescTipoNom() + " QNA " + quincena;
                } else {
                   descripcionNomina = "NOMINA " + tipo.getDescTipoNom() + " QNA " + quincena;
                }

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
                        if (cctOpt.isEmpty()) {
                            registrarError(enc.getNominaKey(), archivoOrigen, "No se encontró CCT: " + reg.getCct());
                            continue;
                        }

                        Optional<PercepcionSegmento> perOpt = percepcionRepository.findByCveConcepto(reg.getCvecon());
                        if (perOpt.isEmpty()) {
                            registrarError(enc.getNominaKey(), archivoOrigen, "No se encontró Percepción: " + reg.getCvecon());
                            continue;
                        }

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
                        if (dedOpt.isEmpty()) {
                            registrarError(enc.getNominaKey(), archivoOrigen, "No se encontró Deducción: " + reg.getCvecon());
                            continue;
                        }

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

                // Después de procesar todas las deducciones (sin compensación)
                BigDecimal netoReal = totalCargos.subtract(totalAbonos);

                // Insertar registro de compensación (si es necesario)
                if (netoReal.compareTo(BigDecimal.ZERO) != 0) {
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
                    detComp.setAbonos(netoReal);
                    nominaDetRepository.save(detComp);
                }

                // Guardar totales (netoReal es la diferencia sin compensar)
                enc.setTotalPercepciones(totalCargos);
                enc.setTotalDeducciones(totalAbonos);  // Esto sigue siendo el total de abonos antes de compensar
                enc.setNeto(netoReal);  // Este es el neto correcto
                nominaEncRepository.save(enc);


                Map<String, Object> resumen = new HashMap<>();
                resumen.put("descripcionNomina", descripcionNomina);
                resumen.put("anio", anio);
                resumen.put("quincena", quincena);
                resumen.put("totalPercepciones", totalCargos);
                resumen.put("totalDeducciones", totalAbonos);
                resumen.put("neto", netoReal);
                resumenFinal.add(resumen);

                logger.info("Nómina '{}' procesada: {} registros, Percepciones: {}, Deducciones: {}, Neto: {}",
                    descripcionNomina,
                    regs.size(),
                    totalCargos,
                    totalAbonos,
                    netoReal);

            } catch (Exception e) {
                // Registrar error general
                registrarError(null, archivoOrigen, "Error procesando grupo " + grupo + ": " + e.getMessage());
                // Continuar con el siguiente grupo
            }
        }

        logger.info("🎉 Procesamiento completo: {} nóminas procesadas, {} errores registrados",
            resumenFinal.size(),
            erroresRegistrados.size());

        return resumenFinal;
    }

    private void registrarError(Long nominaKey, String archivoOrigen, String descripcion) {
        // Guardar en BD (siempre)
        NominaErrores error = new NominaErrores();
        error.setNominaKey(nominaKey);
        error.setArchivoOrigen(archivoOrigen);
        error.setDescripcionError(descripcion);
        nominaErrorRepository.save(error);

        // Imprimir en el log SOLO si es la primera vez que se registra este mensaje
        String claveError = descripcion; // Si quieres más granularidad: nominaKey + descripcion
        if (erroresRegistrados.add(claveError)) {
            logger.warn("⚠️ ERROR: {} (Nómina: {}, Archivo: {})", descripcion, nominaKey, archivoOrigen);
        }
    }

    private String construirClavePercepcion(Cct cct, PercepcionSegmento per, RegistroNominaDTO reg) {
        TipoNomina tipo = tipoNominaRepository.findByCodPagoExcel(reg.getCodPago()).orElse(null);
        String tipoFf = tipo != null ? tipo.getTipoff() : "16";
        String cff = tipo != null ? tipo.getCff() : "F26";

        StringBuilder clave = new StringBuilder();

        // para jubilados
        if ("J".equals(reg.getCvetpl())) {
            // La clave se forma con los campos de la percepción (EPJ)
            clave.append(per.getNue()).append(".");      // "773"
            clave.append(per.getNup()).append(".");      // "1002"
            clave.append(per.getSeg01()).append(".");    // "21111"
            clave.append(per.getSeg02()).append(".");    // "451011"
            clave.append(per.getSeg03()).append(".");    // "4"
            clave.append(tipoFf).append(".");            // "16"
            clave.append(cff).append(".");               // "F26"
            clave.append(per.getSeg04()).append(".");    // "41121.E.011521.251.2214.A"
            
            // Eliminar el último punto
            if (clave.toString().endsWith(".")) {
                clave.deleteCharAt(clave.length() - 1);
            }
            
            return clave.toString();
        }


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

    public List<Map<String, Object>> consultarNominasPorQuincena(int anio, int quincena) {
        List<NominaEnc> nominas = nominaEncRepository.findByAnioAndQuincena(anio, quincena);
        List<Map<String, Object>> resumen = new ArrayList<>();

        for (NominaEnc nomina : nominas) {
            Map<String, Object> item = new HashMap<>();
            item.put("descripcionNomina", nomina.getDescripcionNomina());
            item.put("anio", nomina.getAnio());
            item.put("quincena", nomina.getQuincena());
            item.put("totalPercepciones", nomina.getTotalPercepciones());
            item.put("totalDeducciones", nomina.getTotalDeducciones());
            item.put("neto", nomina.getNeto());
            resumen.add(item);
        }

        return resumen;
    }

}