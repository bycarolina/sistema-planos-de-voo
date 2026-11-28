package com.pas.planosvoo.application.port.in;

import com.pas.planosvoo.domain.entities.Piloto;
import java.util.List;

public interface GerenciarPilotoUseCase {
    Piloto cadastrar(String identificador, String nome);
    List<Piloto> listarTodos();
    Piloto buscarPorIdentificador(String identificador);
}
