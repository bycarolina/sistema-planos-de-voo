package com.pas.planosvoo.application.port.out.persistence;

import com.pas.planosvoo.domain.entities.Aeroporto;
import java.util.List;
import java.util.Optional;

public interface AeroportoPersistencePort {
    Aeroporto salvar(Aeroporto aeroporto);
    Optional<Aeroporto> buscarPorCodigo(String codigo);
    List<Aeroporto> listarTodos();
    boolean existePorCodigo(String codigo);
}
