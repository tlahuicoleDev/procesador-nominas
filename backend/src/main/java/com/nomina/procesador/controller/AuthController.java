package com.nomina.procesador.controller;

import com.nomina.procesador.dto.LoginRequest;
import com.nomina.procesador.dto.LoginResponse;
import com.nomina.procesador.model.Usuario;
import com.nomina.procesador.repository.UsuarioRepository;
import com.nomina.procesador.security.JwtUtil;
import com.nomina.procesador.service.AuditoriaService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.util.Optional;

@RestController
@RequestMapping("/api/auth")
@CrossOrigin(origins = "*")
public class AuthController {

    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;
    private final AuditoriaService auditoriaService;

    public AuthController(UsuarioRepository usuarioRepository, PasswordEncoder passwordEncoder, JwtUtil jwtUtil, AuditoriaService auditoriaService) {
        this.usuarioRepository = usuarioRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtUtil = jwtUtil;
        this.auditoriaService = auditoriaService;
    }


    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody LoginRequest request, HttpServletRequest http) {
        String ip = http.getRemoteAddr();

        String username = request.getUsername() == null
            ? null
            : request.getUsername().trim().toLowerCase();

        if (username == null || username.isBlank()) {
            return ResponseEntity.status(401).body("Credenciales inválidas");
        }

        Optional<Usuario> opt = usuarioRepository.findByUsername(username);

        if (opt.isEmpty()) {
            auditoriaService.registrarAcceso(null, username, "LOGIN_FALLIDO", ip);
            return ResponseEntity.status(401).body("Credenciales inválidas");
        }

        Usuario u = opt.get();
        if (Boolean.FALSE.equals(u.getActivo())) {
            auditoriaService.registrarAcceso(u, username, "LOGIN_INACTIVO", ip);
            return ResponseEntity.status(403).body("Usuario inactivo");
        }

        if (!passwordEncoder.matches(request.getPassword(), u.getPassword())) {
            auditoriaService.registrarAcceso(u, username, "LOGIN_FALLIDO", ip);
            return ResponseEntity.status(401).body("Credenciales inválidas");
        }

        String rol = u.getRol().getNombre();
        String token = jwtUtil.generateToken(username, rol);
        auditoriaService.registrarAcceso(u, username, "LOGIN_OK", ip);

        return ResponseEntity.ok(new LoginResponse(token, username, u.getNombreCompleto(), rol));
    }
}