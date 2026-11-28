package com.pas.planosvoo.application.port.out.persistence;

import com.pas.planosvoo.domain.entities.Piloto;
import java.util.List;
import java.util.Optional;

public interface PilotoPersistencePort {
    Piloto salvar(Piloto piloto);
    Optional<Piloto> buscarPorIdentificador(String identificador);
    List<Piloto> listarTodos();
    boolean existePorIdentificador(String identificador);
}
