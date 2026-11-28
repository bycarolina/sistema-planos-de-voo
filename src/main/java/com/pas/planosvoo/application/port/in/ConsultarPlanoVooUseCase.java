package com.pas.planosvoo.application.port.in;

import com.pas.planosvoo.domain.model.PlanoVoo;
import com.pas.planosvoo.domain.enums.SituacaoPlano;
import java.util.List;
import java.util.UUID;

public interface ConsultarPlanoVooUseCase {
    PlanoVoo buscarPorId(String username, UUID id);
    List<PlanoVoo> listar(String username, SituacaoPlano situacao);
}
