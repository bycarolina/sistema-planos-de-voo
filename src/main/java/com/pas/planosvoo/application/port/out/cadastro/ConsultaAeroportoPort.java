package com.pas.planosvoo.application.port.out.cadastro;

import com.pas.planosvoo.domain.model.Aeroporto;
import java.util.List;
import java.util.Optional;

public interface ConsultaAeroportoPort {
    Optional<Aeroporto> buscarPorCodigo(String codigo);
    List<Aeroporto> listarTodos();
    boolean existePorCodigo(String codigo);
}
