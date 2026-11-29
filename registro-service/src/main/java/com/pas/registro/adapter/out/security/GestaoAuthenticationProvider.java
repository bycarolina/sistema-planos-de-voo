package com.pas.registro.adapter.out.security;

import com.pas.registro.adapter.out.http.GestaoAuthProxy;
import org.springframework.http.HttpHeaders;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.authentication.AuthenticationServiceException;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClientException;

import java.nio.charset.StandardCharsets;
import java.util.List;

@Component
public class GestaoAuthenticationProvider implements AuthenticationProvider {

    private final GestaoAuthProxy proxy;


    public GestaoAuthenticationProvider(GestaoAuthProxy proxy) {
        this.proxy = proxy;
    }

    @Override
    public Authentication authenticate(Authentication authentication) {

        String username = authentication.getName();
        String senha = authentication.getCredentials().toString();

        String authorization = "Basic " +
                HttpHeaders.encodeBasicAuth(
                        username, senha, StandardCharsets.UTF_8);

        try {
            var usuario = proxy.autenticar(authorization);

            if (usuario == null ||
                    !username.equals(usuario.username()) ||
                    !List.of("ADMIN", "OPERADOR").contains(usuario.perfil())) {
                throw new AuthenticationServiceException(
                        "Resposta de autenticacao invalida");
            }

            return new UsernamePasswordAuthenticationToken(
                    usuario.username(),
                    null,
                    List.of(new SimpleGrantedAuthority(
                            "ROLE_" + usuario.perfil()))
            );

        } catch (HttpClientErrorException.Unauthorized e) {
            throw new BadCredentialsException("Credenciais invalidas", e);

        } catch (RestClientException | IllegalStateException e) {
            throw new AuthenticationServiceException(
                    "Servico de autenticacao indisponivel", e);
        }
    }

    @Override
    public boolean supports(Class<?> authentication) {
        return UsernamePasswordAuthenticationToken.class
                .isAssignableFrom(authentication);
    }
}