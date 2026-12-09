package org.idat.biblioteca.config;

import org.idat.biblioteca.model.Usuario;
import org.idat.biblioteca.repository.UsuarioRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
public class PasswordMigrationRunner implements CommandLineRunner {

    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;

    public PasswordMigrationRunner(
            UsuarioRepository usuarioRepository,
            PasswordEncoder passwordEncoder) {
        this.usuarioRepository = usuarioRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    @Transactional
    public void run(String... args) {
        for (Usuario usuario : usuarioRepository.findAll()) {
            String password = usuario.getPassword();

            if (password != null && !yaEstaCifrada(password)) {
                usuario.setPassword(passwordEncoder.encode(password));
                usuarioRepository.save(usuario);
            }
        }
    }

    private boolean yaEstaCifrada(String password) {
        return password.startsWith("$2a$")
            || password.startsWith("$2b$")
            || password.startsWith("$2y$");
    }
}
