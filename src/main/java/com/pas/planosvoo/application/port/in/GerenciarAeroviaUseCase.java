package com.pas.planosvoo.application.port.in;

import com.pas.planosvoo.domain.entities.Aerovia;
import java.util.List;

public interface GerenciarAeroviaUseCase {
    Aerovia cadastrar(String identificador, String origemCodigo, String destinoCodigo, double distanciaKm);
    List<Aerovia> listarTodas();
    Aerovia buscarPorIdentificador(String identificador);
}
