package com.pas.planosvoo.application.usecase;

import com.pas.planosvoo.application.port.in.AbandonarPlanoVooUseCase;
import com.pas.planosvoo.application.port.out.persistence.PlanoVooPersistencePort;
import com.pas.planosvoo.domain.entities.PlanoVoo;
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
    public PlanoVoo executar(UUID planoId) {
        PlanoVoo plano = planoVooPort.buscarPorId(planoId)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Plano de voo não encontrado: " + planoId));
        plano.abandonar();
        return planoVooPort.salvar(plano);
    }
}
