package com.pas.cadastro.application.port.in;

import com.pas.cadastro.domain.model.Aerovia;
import java.util.List;

public interface GerenciarAeroviaUseCase {
    Aerovia cadastrar(String identificador, String origemCodigo, String destinoCodigo, double distanciaKm);
    List<Aerovia> listarTodas();
    Aerovia buscarPorIdentificador(String identificador);

    List<Aerovia> filtrar(String origem, String destino);
}
