package com.fabrica.ehs.auth.seguranca;

import com.fabrica.ehs.auth.dominio.PapelUsuario;
import com.fabrica.ehs.auth.dominio.Usuario;
import com.fabrica.ehs.auth.repositorio.UsuarioRepositorio;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class AdminSeedRunner implements CommandLineRunner {

    private final UsuarioRepositorio usuarioRepositorio;
    private final PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) {
        String emailAdmin = "admin@orbis.com";

        if (!usuarioRepositorio.existsByEmail(emailAdmin)) {
            Usuario admin = Usuario.builder()
                    .nomeCompleto("Administrador Orbis")
                    .email(emailAdmin)
                    .senhaHash(passwordEncoder.encode("Orbis@2026"))
                    .papel(PapelUsuario.SEGURANCA)
                    .ativo(true)
                    .build();

            usuarioRepositorio.save(admin);
            log.info("Usuário admin criado com sucesso: {} / Orbis@2026", emailAdmin);
        }
    }
}