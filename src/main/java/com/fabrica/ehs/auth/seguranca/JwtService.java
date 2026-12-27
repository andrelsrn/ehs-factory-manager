package com.fabrica.ehs.auth.seguranca;

import com.fabrica.ehs.auth.dominio.PapelUsuario;
import com.fabrica.ehs.auth.dominio.Usuario;
import com.fabrica.ehs.auth.dto.UsuarioAutenticado;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;
import java.util.UUID;

@Service
public class JwtService {

    private final SecretKey secretKey;
    private final long expirationMs;

    public JwtService(
            @Value("${jwt.secret}") String secret,
            @Value("${jwt.expiration-ms}") long expirationMs
    ) {
        this.secretKey = Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
        this.expirationMs = expirationMs;
    }

    public String gerarToken(Usuario usuario) {
        Date agora = new Date();
        Date expiracao = new Date(agora.getTime() + expirationMs);

        var builder = Jwts.builder()
                .subject(usuario.getEmail())
                .claim("id", usuario.getId().toString())
                .claim("papel", usuario.getPapel().name())
                .issuedAt(agora)
                .expiration(expiracao);

        if (usuario.getSetor() != null) {
            builder.claim("setorId", usuario.getSetor().getId().toString());
        }

        return builder.signWith(secretKey).compact();
    }

    public UsuarioAutenticado extrairUsuario(String token) {
        Claims claims = Jwts.parser()
                .verifyWith(secretKey)
                .build()
                .parseSignedClaims(token)
                .getPayload();

        UUID id = UUID.fromString(claims.get("id", String.class));
        String email = claims.getSubject();
        PapelUsuario papel = PapelUsuario.valueOf(claims.get("papel", String.class));
        String setorIdStr = claims.get("setorId", String.class);
        UUID setorId = setorIdStr != null ? UUID.fromString(setorIdStr) : null;

        return new UsuarioAutenticado(id, email, papel, setorId);
    }
}