package com.pas.planosvoo.application.usecase;

import com.pas.planosvoo.application.port.in.CancelarPlanoVooUseCase;
import com.pas.planosvoo.application.port.out.persistence.PlanoVooPersistencePort;
import com.pas.planosvoo.application.port.out.persistence.ReservaAeroviaPersistencePort;
import com.pas.planosvoo.application.port.out.persistence.ReservaVagaPersistencePort;
import com.pas.planosvoo.domain.model.PlanoVoo;
import com.pas.planosvoo.domain.exception.RecursoNaoEncontradoException;
import java.time.Clock;
import java.time.LocalDateTime;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class CancelarPlanoVooService implements CancelarPlanoVooUseCase {

    private final PlanoVooPersistencePort planoVooPort;
    private final ReservaAeroviaPersistencePort reservaAeroviaPort;
    private final ReservaVagaPersistencePort reservaVagaPort;
    private final Clock clock;

    public CancelarPlanoVooService(PlanoVooPersistencePort planoVooPort,
                                   ReservaAeroviaPersistencePort reservaAeroviaPort,
                                   ReservaVagaPersistencePort reservaVagaPort,
                                   Clock clock) {
        this.planoVooPort = planoVooPort;
        this.reservaAeroviaPort = reservaAeroviaPort;
        this.reservaVagaPort = reservaVagaPort;
        this.clock = clock;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public PlanoVoo executar(String username, UUID planoId) {
        PlanoVoo plano = planoVooPort.buscarPorId(planoId)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Plano de voo não encontrado: " + planoId));
        plano.garantirProprietario(username);

        plano.cancelar(LocalDateTime.now(clock));

        reservaAeroviaPort.removerPorPlanoVooId(plano.getId());
        reservaVagaPort.removerPorPlanoVooId(plano.getId());

        return planoVooPort.salvar(plano);
    }
}
