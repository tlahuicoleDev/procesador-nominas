package com.nomina.procesador.service;

import com.nomina.procesador.dto.RegistroNominaDTO;
import com.nomina.procesador.dto.ResumenNominaDTO;
import com.nomina.procesador.model.TipoNomina;
import com.nomina.procesador.repository.TipoNominaRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class ProcesamientoService {

    @Autowired
    private TipoNominaRepository tipoNominaRepository;


    // Mapa de agrupación: letra -> nombre del grupo (regla de negocio)
    private static final Map<String, String> MAPA_AGRUPACION = new HashMap<>();
    static {
        MAPA_AGRUPACION.put("A", "CONFIANZA ESTATAL");
        MAPA_AGRUPACION.put("C", "CONFIANZA ESTATAL");
        MAPA_AGRUPACION.put("S", "COMISIONADOS");
        MAPA_AGRUPACION.put("F", "ESTATAL"); // 91 y 92 se agrupan aquí
        MAPA_AGRUPACION.put("E", "IMSS");
        MAPA_AGRUPACION.put("H", "HONORARIOS");
        MAPA_AGRUPACION.put("J", "JUBILADOS");
    }

    public List<ResumenNominaDTO> procesarRegistros(List<RegistroNominaDTO> registros) {
        // Mapa para agrupar por cod_pago_excel (el número 91, 92, 93, etc.)
        Map<String, ResumenNominaDTO> mapaResumen = new HashMap<>();

        // Cargamos todos los tipos de nómina de la BD una sola vez
        List<TipoNomina> tipos = tipoNominaRepository.findAll();
        // Creamos un mapa auxiliar: cod_pago_excel -> TipoNomina
        Map<String, TipoNomina> mapaTipos = new HashMap<>();

        for (TipoNomina tipo : tipos) {
            mapaTipos.put(tipo.getCveTipo(), tipo);
        }

        for (RegistroNominaDTO registro : registros) {
            // Obtenemos el grupo al que pertenece este registro (regla de negocio)
            String grupo = MAPA_AGRUPACION.getOrDefault(registro.getCvetpl(), "OTROS");

            // Si no existe el grupo en el mapa, lo creamos
            ResumenNominaDTO resumen = mapaResumen.get(grupo);
            if (resumen == null) {
                resumen = new ResumenNominaDTO();
                resumen.setTipoNomina(grupo); // Usamos el nombre del grupo
                resumen.setCveTipo(registro.getCvetpl()); // Mantenemos la letra original para referencia
                
                resumen.setTotalPercepciones(0.0);
                resumen.setTotalDeducciones(0.0);
                resumen.setDetalle(new ArrayList<>());
                mapaResumen.put(grupo, resumen);
            }

            // Acumulamos importes según sea Percepción (P) o Deducción (D)
            if ("P".equals(registro.getTipoConceptoFinal())) {
                resumen.setTotalPercepciones(resumen.getTotalPercepciones() + registro.getImporteFinal());
            } else if ("D".equals(registro.getTipoConceptoFinal())) {
                resumen.setTotalDeducciones(resumen.getTotalDeducciones() + registro.getImporteFinal());
            }

            // (Opcional) Agregamos el registro al detalle
            resumen.getDetalle().add(registro);
        }

        // Calculamos el neto para cada tipo
        for (ResumenNominaDTO resumen : mapaResumen.values()) {
            resumen.setNeto(resumen.getTotalPercepciones() - resumen.getTotalDeducciones());
        }

        return new ArrayList<>(mapaResumen.values());
    }
}