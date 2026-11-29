package com.pas.cadastro.infrastructure.config;

import com.pas.cadastro.adapter.out.security.GestaoAuthenticationProvider;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
public class SecurityConfig {

    @Bean
    public SecurityFilterChain securityFilterChain(
            HttpSecurity http,
            GestaoAuthenticationProvider provider) throws Exception {

        http
                .authenticationManager(new org.springframework.security.authentication.ProviderManager(provider))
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
                                "/api/aeroportos",
                                "/api/aerovias")
                        .hasRole("ADMIN")

                        .requestMatchers(HttpMethod.GET,
                                "/api/aeroportos/**",
                                "/api/aerovias/**")
                        .hasAnyRole("ADMIN", "OPERADOR", "SERVICO")

                        .anyRequest().denyAll())

                .httpBasic(basic -> basic.authenticationEntryPoint(
                        (request, response, exception) -> {

                            if (exception instanceof
                                    org.springframework.security.authentication.AuthenticationServiceException) {

                                response.setStatus(503);
                                response.setContentType("application/json");
                                response.setCharacterEncoding("UTF-8");
                                response.getWriter().write(
                                        "{\"status\":503,\"erro\":\"Servico de autenticacao indisponivel\"}");

                            } else {
                                response.setHeader(
                                        "WWW-Authenticate", "Basic realm=\"Realm\"");
                                response.setStatus(401);
                            }
                        }));

        return http.build();
    }
}