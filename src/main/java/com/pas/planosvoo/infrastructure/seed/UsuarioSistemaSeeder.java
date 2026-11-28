package com.pas.planosvoo.infrastructure.seed;

import com.pas.planosvoo.application.port.in.GerenciarUsuarioSistemaUseCase;
import com.pas.planosvoo.application.port.out.persistence.UsuarioSistemaPersistencePort;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

@Component
@Profile("demo")
@Order(1)
public class UsuarioSistemaSeeder implements CommandLineRunner {

    private final GerenciarUsuarioSistemaUseCase usuarioUseCase;
    private final UsuarioSistemaPersistencePort usuarioPort;

    public UsuarioSistemaSeeder(
            GerenciarUsuarioSistemaUseCase usuarioUseCase,
            UsuarioSistemaPersistencePort usuarioPort) {
        this.usuarioUseCase = usuarioUseCase;
        this.usuarioPort = usuarioPort;
    }

    @Override
    public void run(String... args) {
        cadastrarSeNaoExistir("admin", "admin123", "ADMIN");
        cadastrarSeNaoExistir("operador1", "operador123", "OPERADOR");
        cadastrarSeNaoExistir("operador2", "operador456", "OPERADOR");
    }

    private void cadastrarSeNaoExistir(
            String username, String senha, String perfil) {

        if (!usuarioPort.existePorUsername(username)) {
            usuarioUseCase.cadastrar(username, senha, perfil);
        }
    }
}
