package com.pas.planosvoo.application.port.out.cadastro;

import com.pas.planosvoo.domain.model.Aerovia;
import java.util.List;
import java.util.Optional;

public interface ConsultaAeroviaPort {
    Optional<Aerovia> buscarPorIdentificador(String identificador);
    List<Aerovia> listarTodas();
    boolean existePorIdentificador(String identificador);
}
