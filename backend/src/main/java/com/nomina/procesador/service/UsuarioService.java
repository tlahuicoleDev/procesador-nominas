package com.nomina.procesador.service;

import com.nomina.procesador.dto.ActualizarUsuarioRequest;
import com.nomina.procesador.dto.CrearUsuarioRequest;
import com.nomina.procesador.dto.UsuarioDTO;
import com.nomina.procesador.model.Rol;
import com.nomina.procesador.model.Usuario;
import com.nomina.procesador.repository.RolRepository;
import com.nomina.procesador.repository.UsuarioRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class UsuarioService {

    private final UsuarioRepository usuarioRepository;
    private final RolRepository rolRepository;
    private final PasswordEncoder passwordEncoder;

    public UsuarioService(UsuarioRepository usuarioRepository, RolRepository rolRepository, PasswordEncoder passwordEncoder) {
        this.usuarioRepository = usuarioRepository;
        this.rolRepository = rolRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public List<UsuarioDTO> listar() {
        return usuarioRepository.findAll().stream().map(this::toDTO).collect(Collectors.toList());
    }

    public UsuarioDTO crear(CrearUsuarioRequest req) {
        if (usuarioRepository.existsByUsername(req.getUsername())) {
            throw new IllegalArgumentException("El usuario ya existe");
        }
        if (req.getPassword() == null || req.getPassword().length() < 8) {
            throw new IllegalArgumentException("La contraseña debe tener al menos 8 caracteres");
        }
        Rol rol = rolRepository.findByNombre(req.getRol())
                .orElseThrow(() -> new IllegalArgumentException("Rol inválido"));

        Usuario u = new Usuario();
        u.setUsername(req.getUsername());
        u.setPassword(passwordEncoder.encode(req.getPassword()));
        u.setNombreCompleto(req.getNombreCompleto());
        u.setRol(rol);
        u.setActivo(true);
        return toDTO(usuarioRepository.save(u));
    }

    public UsuarioDTO actualizar(Long id, ActualizarUsuarioRequest req) {
        Usuario u = usuarioRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Usuario no encontrado"));

        if (esMismoUsuario(id) && Boolean.FALSE.equals(req.getActivo())) {
            throw new IllegalArgumentException("No puedes desactivar tu propio usuario");
        }

        if (esMismoUsuario(id) && req.getRol() != null && !"ADMIN".equals(req.getRol())) {
            throw new IllegalArgumentException("No puedes cambiar tu propio rol de ADMIN");
        }

        if (esMismoUsuario(id) && req.getUsername() != null
                && !req.getUsername().equals(u.getUsername())) {
            throw new IllegalArgumentException("No puedes cambiar tu propio nombre de usuario");
        }

        if (req.getUsername() != null && !req.getUsername().isBlank()
                && !req.getUsername().equals(u.getUsername())) {
            if (usuarioRepository.existsByUsername(req.getUsername())) {
                throw new IllegalArgumentException("El nombre de usuario ya existe");
            }
            u.setUsername(req.getUsername());
        }

        if (req.getNombreCompleto() != null) u.setNombreCompleto(req.getNombreCompleto());

        if (req.getRol() != null) {
            Rol rol = rolRepository.findByNombre(req.getRol())
                    .orElseThrow(() -> new IllegalArgumentException("Rol inválido"));
            u.setRol(rol);
        }

        if (req.getActivo() != null) u.setActivo(req.getActivo());

        return toDTO(usuarioRepository.save(u));
    }

    public void resetPassword(Long id, String nuevaPassword) {
        if (nuevaPassword == null || nuevaPassword.length() < 8) {
            throw new IllegalArgumentException("La contraseña debe tener al menos 8 caracteres");
        }
        Usuario u = usuarioRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Usuario no encontrado"));
        u.setPassword(passwordEncoder.encode(nuevaPassword));
        usuarioRepository.save(u);
    }

    public void desactivar(Long id) {
        if (esMismoUsuario(id)) {
            throw new IllegalArgumentException("No puedes desactivar tu propio usuario");
        }
        Usuario u = usuarioRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Usuario no encontrado"));
        u.setActivo(false);
        usuarioRepository.save(u);
    }

    private String usuarioAutenticado() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        return auth != null ? auth.getName() : null;
    }

    private boolean esMismoUsuario(Long id) {
        Usuario actual = usuarioRepository.findByUsername(usuarioAutenticado()).orElse(null);
        return actual != null && actual.getId().equals(id);
    }

    private UsuarioDTO toDTO(Usuario u) {
        UsuarioDTO d = new UsuarioDTO();
        d.setId(u.getId());
        d.setUsername(u.getUsername());
        d.setNombreCompleto(u.getNombreCompleto());
        d.setRol(u.getRol().getNombre());
        d.setActivo(u.getActivo());
        d.setFechaCreacion(u.getFechaCreacion());
        return d;
    }
}