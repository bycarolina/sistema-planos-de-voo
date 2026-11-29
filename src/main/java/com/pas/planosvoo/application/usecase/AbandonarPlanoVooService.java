package com.pas.planosvoo.application.usecase;

import com.pas.planosvoo.application.port.in.AbandonarPlanoVooUseCase;
import com.pas.planosvoo.application.port.out.persistence.PlanoVooPersistencePort;
import com.pas.planosvoo.domain.model.PlanoVoo;
import com.pas.planosvoo.domain.exception.RecursoNaoEncontradoException;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AbandonarPlanoVooService implements AbandonarPlanoVooUseCase {

    private final PlanoVooPersistencePort planoVooPort;

    public AbandonarPlanoVooService(PlanoVooPersistencePort planoVooPort) {
        this.planoVooPort = planoVooPort;
    }

    @Override
    @Transactional
    public PlanoVoo executar(String username, UUID planoId) {
        PlanoVoo plano = planoVooPort.buscarPorId(planoId)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Plano de voo nao encontrado: " + planoId));
        plano.garantirProprietario(username);
        plano.abandonar();
        return planoVooPort.salvar(plano);
    }
}
