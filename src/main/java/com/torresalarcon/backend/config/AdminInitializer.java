package com.torresalarcon.backend.config;

import com.torresalarcon.backend.entity.*;
import com.torresalarcon.backend.repository.UsuarioRepository;
import org.slf4j.*;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
public class AdminInitializer implements CommandLineRunner {
    private static final Logger log = LoggerFactory.getLogger(AdminInitializer.class);
    private final UsuarioRepository repository;
    private final PasswordEncoder encoder;
    private final String username, password, name, email;
    public AdminInitializer(UsuarioRepository repository, PasswordEncoder encoder,
            @Value("${app.admin.username:}") String username, @Value("${app.admin.password:}") String password,
            @Value("${app.admin.name:}") String name, @Value("${app.admin.email:}") String email) {
        this.repository = repository; this.encoder = encoder; this.username = username; this.password = password; this.name = name; this.email = email;
    }
    @Override @Transactional public void run(String... args) {
        if (repository.count() != 0) return;
        if (username.isBlank() || password.isBlank() || name.isBlank() || email.isBlank()) {
            log.info("No se creó administrador inicial: configure APP_ADMIN_USERNAME, APP_ADMIN_PASSWORD, APP_ADMIN_NAME y APP_ADMIN_EMAIL");
            return;
        }
        repository.save(Usuario.builder().username(username.trim()).password(encoder.encode(password)).nombre(name.trim())
                .email(email.trim()).rol(RolUsuario.ADMIN).activo(true).build());
        log.info("Administrador inicial creado para el usuario configurado en APP_ADMIN_USERNAME");
    }
}
