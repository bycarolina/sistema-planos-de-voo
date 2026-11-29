package com.pas.cadastro.application.port.in;

import com.pas.cadastro.domain.model.Aeroporto;
import java.util.List;

public interface GerenciarAeroportoUseCase {
    Aeroporto cadastrar(String codigo, String nome, int totalVagas);
    List<Aeroporto> listarTodos();
    Aeroporto buscarPorCodigo(String codigo);

    List<Integer> listarVagas(String codigo);
}
