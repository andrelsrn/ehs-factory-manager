package com.fabrica.ehs.auth.seguranca;

import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

@Configuration
@EnableWebSecurity
@EnableMethodSecurity
@RequiredArgsConstructor
public class SecurityConfig {

    private final JwtAuthenticationFilter jwtFilter;

    @Bean
    public org.springframework.boot.web.servlet.FilterRegistrationBean<JwtAuthenticationFilter> jwtFilterRegistration(
            JwtAuthenticationFilter filter) {
        var registration = new org.springframework.boot.web.servlet.FilterRegistrationBean<>(filter);
        registration.setEnabled(false); // Evita o Tomcat chamar init() no proxy fora do Spring Security
        return registration;
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        return http
                .csrf(AbstractHttpConfigurer::disable)
                .cors(Customizer.withDefaults())
                .sessionManagement(s -> s.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .exceptionHandling(ex -> ex
                        .authenticationEntryPoint((request, response, authException) ->
                                response.sendError(HttpServletResponse.SC_UNAUTHORIZED, "Não autenticado"))
                )
                .authorizeHttpRequests(auth -> auth
                        // Rotas públicas (Login + QR Code /reportar + Docs)
                        .requestMatchers("/api/v1/auth/login").permitAll()
                        .requestMatchers(HttpMethod.POST, "/api/v1/observacoes").permitAll()
                        .requestMatchers(HttpMethod.GET, "/api/v1/setores").permitAll()
                        .requestMatchers("/v3/api-docs/**", "/swagger-ui/**", "/actuator/health", "/error").permitAll()

                        // Saúde Ocupacional e Prontuário: exclusivo SAUDE (exceto GET /afastamentos, que mascara CID para SEGURANCA)
                        .requestMatchers(HttpMethod.GET, "/api/v1/saude/afastamentos").hasAnyRole("SAUDE", "SEGURANCA")
                        .requestMatchers("/api/v1/saude/**").hasRole("SAUDE")

                        // Observações (tratativa) e Acidentes (investigação): SEGURANCA e SUPERVISOR
                        .requestMatchers(HttpMethod.GET, "/api/v1/observacoes/**").hasAnyRole("SEGURANCA", "SUPERVISOR")
                        .requestMatchers(HttpMethod.PATCH, "/api/v1/observacoes/*/tratar").hasAnyRole("SEGURANCA", "SUPERVISOR")
                        .requestMatchers(HttpMethod.GET, "/api/v1/acidentes/**").hasAnyRole("SEGURANCA", "SUPERVISOR")
                        .requestMatchers(HttpMethod.PATCH, "/api/v1/acidentes/*/analise-holistica").hasAnyRole("SEGURANCA", "SUPERVISOR")

                        // Leitura de colaboradores liberada para SAUDE (agendamento de consultas, ASOs e afastamentos)
                        .requestMatchers(HttpMethod.GET, "/api/v1/colaboradores/**").hasAnyRole("SEGURANCA", "SAUDE", "SUPERVISOR")

                        // Treinamentos (Catálogo de NRs e Carteirinha Digital): SEGURANCA e SUPERVISOR
                        .requestMatchers(HttpMethod.GET, "/api/v1/treinamentos/**").hasAnyRole("SEGURANCA", "SUPERVISOR")

                        // Demais módulos (Dashboard, Kaizens, EPIs, Pirâmide)
                        .requestMatchers(HttpMethod.GET, "/api/v1/kaizens/**").hasAnyRole("SEGURANCA", "SAUDE", "SUPERVISOR")
                        .requestMatchers("/api/v1/dashboard/**").hasAnyRole("SEGURANCA", "SAUDE", "SUPERVISOR")
                        .anyRequest().hasRole("SEGURANCA")
                )
                .addFilterBefore(jwtFilter, UsernamePasswordAuthenticationFilter.class)
                .build();
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}