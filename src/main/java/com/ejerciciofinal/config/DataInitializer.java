package com.ejerciciofinal.config;

import com.ejerciciofinal.model.Rol;
import com.ejerciciofinal.model.Usuario;
import com.ejerciciofinal.repository.UsuarioRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
public class DataInitializer implements CommandLineRunner {

    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;

    public DataInitializer(UsuarioRepository usuarioRepository, PasswordEncoder passwordEncoder) {
        this.usuarioRepository = usuarioRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) {
        if (usuarioRepository.count() > 0) return;

        usuarioRepository.save(new Usuario("admin", passwordEncoder.encode("admin"),
                "admin@ejerciciofinal.com", Rol.ADMIN));
        usuarioRepository.save(new Usuario("user", passwordEncoder.encode("user"),
                "user@ejerciciofinal.com", Rol.USER));
    }
}
