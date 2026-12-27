package com.fabrica.ehs.auth.controlador;

import com.fabrica.ehs.auth.dominio.Usuario;
import com.fabrica.ehs.auth.dto.LoginRequest;
import com.fabrica.ehs.auth.dto.LoginResponse;
import com.fabrica.ehs.auth.repositorio.UsuarioRepositorio;
import com.fabrica.ehs.auth.seguranca.JwtService;
import com.fabrica.ehs.comum.excecao.RegraNegocioException;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/auth")
@RequiredArgsConstructor
public class AuthControlador {

    private final UsuarioRepositorio usuarioRepositorio;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    @PostMapping("/login")
    public LoginResponse login(@RequestBody @Valid LoginRequest request) {
        Usuario usuario = usuarioRepositorio.buscarAtivoPorEmail(request.email().trim().toLowerCase())
                .orElseThrow(() -> new RegraNegocioException("CREDENCIAIS_INVALIDAS", "E-mail ou senha inválidos."));

        if (!passwordEncoder.matches(request.senha(), usuario.getSenhaHash())) {
            throw new RegraNegocioException("CREDENCIAIS_INVALIDAS", "E-mail ou senha inválidos.");
        }

        String token = jwtService.gerarToken(usuario);

        return new LoginResponse(
                token,
                usuario.getId(),
                usuario.getNomeCompleto(),
                usuario.getEmail(),
                usuario.getPapel(),
                usuario.getSetor() != null ? usuario.getSetor().getId() : null,
                usuario.getSetor() != null ? usuario.getSetor().getNome() : null
        );
    }
}