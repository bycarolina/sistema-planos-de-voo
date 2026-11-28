package com.pas.planosvoo.application.port.in;

import com.pas.planosvoo.domain.entities.Aeroporto;
import java.util.List;

public interface GerenciarAeroportoUseCase {
    Aeroporto cadastrar(String codigo, String nome, int totalVagas);
    List<Aeroporto> listarTodos();
    Aeroporto buscarPorCodigo(String codigo);
}
