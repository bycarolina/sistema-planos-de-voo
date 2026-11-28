package com.pas.planosvoo.application.port.out.persistence;

import com.pas.planosvoo.domain.entities.Aeronave;
import java.util.List;
import java.util.Optional;

public interface AeronavePersistencePort {
    Aeronave salvar(Aeronave aeronave);
    Optional<Aeronave> buscarPorPrefixo(String prefixo);
    List<Aeronave> listarTodas();
    boolean existePorPrefixo(String prefixo);
}
