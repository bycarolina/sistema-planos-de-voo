package com.pas.planosvoo.application.port.out.persistence;

import com.pas.planosvoo.domain.model.PlanoVoo;
import com.pas.planosvoo.domain.enums.SituacaoPlano;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface PlanoVooPersistencePort {
    PlanoVoo salvar(PlanoVoo planoVoo);
    Optional<PlanoVoo> buscarPorId(UUID id);
    List<PlanoVoo> listarTodos();
    List<PlanoVoo> listarPorSituacao(SituacaoPlano situacao);

    List<PlanoVoo> listarPorCriador(String criador);
    List<PlanoVoo> listarPorCriadorESituacao(String criador, SituacaoPlano situacao);
}
