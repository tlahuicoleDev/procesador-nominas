package com.nomina.procesador.service;

import com.nomina.procesador.model.AuditoriaAcceso;
import com.nomina.procesador.model.AuditoriaActividad;
import com.nomina.procesador.model.Usuario;
import com.nomina.procesador.repository.AuditoriaAccesoRepository;
import com.nomina.procesador.repository.AuditoriaActividadRepository;
import org.springframework.stereotype.Service;

@Service
public class AuditoriaService {

    private final AuditoriaAccesoRepository accesoRepository;
    private final AuditoriaActividadRepository actividadRepository;

    public AuditoriaService(AuditoriaAccesoRepository accesoRepository, AuditoriaActividadRepository actividadRepository) {
        this.accesoRepository = accesoRepository;
        this.actividadRepository = actividadRepository;
    }

    public void registrarAcceso(Usuario usuario, String username, String accion, String ip) {
        AuditoriaAcceso a = new AuditoriaAcceso();
        a.setUsuarioId(usuario != null ? usuario.getId() : null);
        a.setUsername(username);
        a.setAccion(accion);
        a.setIp(ip);
        accesoRepository.save(a);
    }

    public void registrarActividad(Usuario usuario, String accion, Long nominaKey, String archivo, String ip) {
        AuditoriaActividad a = new AuditoriaActividad();
        a.setUsuarioId(usuario != null ? usuario.getId() : null);
        a.setUsername(usuario != null ? usuario.getUsername() : null);
        a.setAccion(accion);
        a.setNominaKey(nominaKey);
        a.setArchivo(archivo);
        a.setIp(ip);
        actividadRepository.save(a);
    }
}