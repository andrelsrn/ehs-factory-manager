package com.fabrica.ehs.auth.seguranca;

import com.fabrica.ehs.auth.dominio.PapelUsuario;
import com.fabrica.ehs.auth.dominio.Usuario;
import com.fabrica.ehs.auth.repositorio.UsuarioRepositorio;
import com.fabrica.ehs.rh.dominio.SetorFabril;
import com.fabrica.ehs.rh.repositorio.SetorFabrilRepositorio;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Slf4j
@Component
@RequiredArgsConstructor
public class SupervisorSeedRunner implements CommandLineRunner {

    private final UsuarioRepositorio usuarioRepositorio;
    private final SetorFabrilRepositorio setorRepositorio;
    private final PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) {
        String emailSupervisor = "supervisor@orbis.com";

        if (!usuarioRepositorio.existsByEmail(emailSupervisor)) {
            SetorFabril setor = setorRepositorio
                    .findById(UUID.fromString("11111111-1111-1111-1111-111111111111"))
                    .orElseGet(() -> setorRepositorio.findByAtivoTrueOrderByNomeAsc().stream()
                            .findFirst()
                            .orElse(null));

            Usuario supervisor = Usuario.builder()
                    .nomeCompleto("Supervisor Orbis")
                    .email(emailSupervisor)
                    .senhaHash(passwordEncoder.encode("Orbis@2026"))
                    .papel(PapelUsuario.SUPERVISOR)
                    .setor(setor)
                    .ativo(true)
                    .build();

            usuarioRepositorio.save(supervisor);
            log.info("Usuário supervisor criado com sucesso: {} / Orbis@2026 (setor: {})",
                    emailSupervisor, setor != null ? setor.getNome() : "NENHUM");
        }
    }
}
