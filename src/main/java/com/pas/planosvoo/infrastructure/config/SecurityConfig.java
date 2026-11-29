package com.pas.planosvoo.infrastructure.config;

import com.pas.planosvoo.application.port.out.persistence.UsuarioSistemaPersistencePort;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
public class SecurityConfig {

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public UserDetailsService userDetailsService(
            UsuarioSistemaPersistencePort usuarioPort) {

        return username -> usuarioPort.buscarPorUsername(username)
                .map(usuario -> User.builder()
                        .username(usuario.getUsername())
                        .password(usuario.getSenha())
                        .roles(usuario.getPerfil())
                        .build())
                .orElseThrow(() -> new UsernameNotFoundException(
                        "Usuario nao encontrado"));
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http)
            throws Exception {

        http
                .csrf(csrf -> csrf.disable())
                .cors(Customizer.withDefaults())
                .sessionManagement(session -> session
                        .sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authorizeHttpRequests(auth -> auth

                        .requestMatchers(
                                "/swagger-ui.html",
                                "/swagger-ui/**",
                                "/v3/api-docs/**")
                        .permitAll()

                        .requestMatchers(HttpMethod.POST,
                                "/api/usuarios-sistema",
                                "/api/aeroportos",
                                "/api/aerovias",
                                "/api/pilotos",
                                "/api/aeronaves")
                        .hasRole("ADMIN")

                        .requestMatchers(HttpMethod.GET,
                                "/api/usuarios-sistema/me")
                        .hasAnyRole("ADMIN", "OPERADOR")

                        .requestMatchers("/api/planos-voo/**")
                        .hasAnyRole("ADMIN", "OPERADOR")

                        .requestMatchers(HttpMethod.GET,
                                "/api/aeroportos/**",
                                "/api/aerovias/**",
                                "/api/pilotos/**",
                                "/api/aeronaves/**",
                                "/api/disponibilidade/**")
                        .hasAnyRole("ADMIN", "OPERADOR")

                        .anyRequest().denyAll())

                .httpBasic(Customizer.withDefaults());

        return http.build();
    }
}
