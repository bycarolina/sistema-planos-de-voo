package com.pas.planosvoo.application.port.in;

import com.pas.planosvoo.application.dto.CadastrarAeronaveCommand;
import com.pas.planosvoo.domain.model.Aeronave;
import java.util.List;

public interface GerenciarAeronaveUseCase {
    Aeronave cadastrar(CadastrarAeronaveCommand command);
    List<Aeronave> listarTodas();
    Aeronave buscarPorPrefixo(String prefixo);
}
