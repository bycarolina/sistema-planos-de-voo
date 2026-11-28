package com.pas.planosvoo.application.usecase;

import com.pas.planosvoo.application.port.in.ConsultarPlanoVooUseCase;
import com.pas.planosvoo.application.port.out.persistence.PlanoVooPersistencePort;
import com.pas.planosvoo.domain.model.PlanoVoo;
import com.pas.planosvoo.domain.enums.SituacaoPlano;
import com.pas.planosvoo.domain.exception.RecursoNaoEncontradoException;
import java.util.List;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ConsultarPlanoVooService implements ConsultarPlanoVooUseCase {

    private final PlanoVooPersistencePort planoVooPort;

    public ConsultarPlanoVooService(PlanoVooPersistencePort planoVooPort) {
        this.planoVooPort = planoVooPort;
    }

    @Override
    @Transactional(readOnly = true)
    public PlanoVoo buscarPorId(String username, UUID id) {
        PlanoVoo plano = planoVooPort.buscarPorId(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException(
                        "Plano de voo nao encontrado: " + id));

        plano.garantirProprietario(username);
        return plano;
    }

    @Override
    @Transactional(readOnly = true)
    public List<PlanoVoo> listar(String username, SituacaoPlano situacao) {
        if (situacao == null) {
            return planoVooPort.listarPorCriador(username);
        }
        return planoVooPort.listarPorCriadorESituacao(username, situacao);
    }
}
