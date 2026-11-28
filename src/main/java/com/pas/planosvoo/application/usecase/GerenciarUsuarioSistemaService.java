package com.pas.planosvoo.application.usecase;

import com.pas.planosvoo.application.port.in.GerenciarUsuarioSistemaUseCase;
import com.pas.planosvoo.application.port.out.persistence.UsuarioSistemaPersistencePort;
import com.pas.planosvoo.application.port.out.security.PasswordEncoderPort;
import com.pas.planosvoo.domain.exception.DominioException;
import com.pas.planosvoo.domain.model.UsuarioSistema;
import java.nio.charset.StandardCharsets;
import java.util.Locale;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class GerenciarUsuarioSistemaService
        implements GerenciarUsuarioSistemaUseCase {

    private final UsuarioSistemaPersistencePort usuarioPort;
    private final PasswordEncoderPort passwordEncoder;

    public GerenciarUsuarioSistemaService(
            UsuarioSistemaPersistencePort usuarioPort,
            PasswordEncoderPort passwordEncoder) {
        this.usuarioPort = usuarioPort;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    @Transactional
    public UsuarioSistema cadastrar(
            String username, String senha, String perfil) {

        if (username == null || username.isBlank()
                || username.trim().length() > 100) {
            throw new DominioException("Username invalido.");
        }

        if (senha == null || senha.isBlank() || senha.length() < 8
                || senha.getBytes(StandardCharsets.UTF_8).length > 72) {
            throw new DominioException("Senha invalida.");
        }

        String usernameNormalizado = username.trim();

        String perfilNormalizado =
                perfil == null || perfil.isBlank()
                ? "OPERADOR"
                : perfil.trim().toUpperCase(Locale.ROOT);

        if (!"ADMIN".equals(perfilNormalizado)
                && !"OPERADOR".equals(perfilNormalizado)) {
            throw new DominioException("Perfil de usuario invalido.");
        }

        if (usuarioPort.existePorUsername(usernameNormalizado)) {
            throw new DominioException("Usuario ja cadastrado.");
        }

        UsuarioSistema usuario = new UsuarioSistema(
                null,
                usernameNormalizado,
                passwordEncoder.encode(senha),
                perfilNormalizado
        );

        return usuarioPort.salvar(usuario);
    }
}
