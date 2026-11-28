package com.pas.planosvoo.application.port.out.persistence;

import com.pas.planosvoo.domain.entities.Aerovia;
import java.util.List;
import java.util.Optional;

public interface AeroviaPersistencePort {
    Aerovia salvar(Aerovia aerovia);
    Optional<Aerovia> buscarPorIdentificador(String identificador);
    List<Aerovia> listarTodas();
    boolean existePorIdentificador(String identificador);
}
