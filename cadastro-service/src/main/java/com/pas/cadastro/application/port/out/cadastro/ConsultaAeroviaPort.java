package com.pas.cadastro.application.port.out.cadastro;

import com.pas.cadastro.domain.model.Aerovia;
import java.util.List;
import java.util.Optional;

public interface ConsultaAeroviaPort {
    Optional<Aerovia> buscarPorIdentificador(String identificador);
    List<Aerovia> listarTodas();
    boolean existePorIdentificador(String identificador);
}
