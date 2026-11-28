package com.pas.planosvoo.application.port.out.persistence;

import com.pas.planosvoo.domain.model.UsuarioSistema;
import java.util.Optional;

public interface UsuarioSistemaPersistencePort {

    UsuarioSistema salvar(UsuarioSistema usuario);

    Optional<UsuarioSistema> buscarPorUsername(String username);

    boolean existePorUsername(String username);
}
