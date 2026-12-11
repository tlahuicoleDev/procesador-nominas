package com.nomina.procesador.config;

import com.nomina.procesador.model.Rol;
import com.nomina.procesador.model.Usuario;
import com.nomina.procesador.repository.RolRepository;
import com.nomina.procesador.repository.UsuarioRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
public class DataInitializer implements CommandLineRunner {

    private final UsuarioRepository usuarioRepository;
    private final RolRepository rolRepository;
    private final PasswordEncoder passwordEncoder;

    public DataInitializer(UsuarioRepository usuarioRepository, RolRepository rolRepository, PasswordEncoder passwordEncoder) {
        this.usuarioRepository = usuarioRepository;
        this.rolRepository = rolRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) {
       /*  Rol admin = crearRolSiNoExiste("ADMIN", "Acceso total al sistema");
        Rol carga = crearRolSiNoExiste("CARGA", "Puede consultar y cargar nóminas");
        Rol consulta = crearRolSiNoExiste("CONSULTA", "Solo consulta y descarga");

        crearUsuarioSiNoExiste("admin", "admin12345", "Administrador del sistema", admin);
        crearUsuarioSiNoExiste("carga", "carga12345", "Usuario de carga", carga);
        crearUsuarioSiNoExiste("consulta", "consulta1234", "Usuario de consulta", consulta);*/
    }

    private Rol crearRolSiNoExiste(String nombre, String descripcion) {
        return rolRepository.findByNombre(nombre).orElseGet(() -> {
            Rol r = new Rol();
            r.setNombre(nombre);
            r.setDescripcion(descripcion);
            return rolRepository.save(r);
        });
    }

    private void crearUsuarioSiNoExiste(String username, String pass, String nombre, Rol rol) {
        if (!usuarioRepository.existsByUsername(username)) {
            Usuario u = new Usuario();
            u.setUsername(username);
            u.setPassword(passwordEncoder.encode(pass));
            u.setNombreCompleto(nombre);
            u.setRol(rol);
            u.setActivo(true);
            usuarioRepository.save(u);
        }
    }
}