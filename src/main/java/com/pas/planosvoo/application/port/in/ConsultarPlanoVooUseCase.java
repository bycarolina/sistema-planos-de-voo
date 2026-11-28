package com.pas.planosvoo.application.port.in;

import com.pas.planosvoo.domain.entities.PlanoVoo;
import com.pas.planosvoo.domain.enums.SituacaoPlano;
import java.util.List;
import java.util.UUID;

public interface ConsultarPlanoVooUseCase {
    PlanoVoo buscarPorId(UUID id);
    List<PlanoVoo> listar(SituacaoPlano situacao);
}
