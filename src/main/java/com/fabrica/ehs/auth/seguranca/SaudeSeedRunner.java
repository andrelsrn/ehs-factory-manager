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
public class SaudeSeedRunner implements CommandLineRunner {

    private final UsuarioRepositorio usuarioRepositorio;
    private final PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) {
        String emailSaude = "saude@orbis.com";

        if (!usuarioRepositorio.existsByEmail(emailSaude)) {
            Usuario saude = Usuario.builder()
                    .nomeCompleto("Saúde Orbis")
                    .email(emailSaude)
                    .senhaHash(passwordEncoder.encode("Orbis@2026"))
                    .papel(PapelUsuario.SAUDE)
                    .ativo(true)
                    .build();

            usuarioRepositorio.save(saude);
            log.info("Usuário de saúde criado com sucesso: {} / Orbis@2026", emailSaude);
        }
    }
}