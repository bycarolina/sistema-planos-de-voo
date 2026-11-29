package com.pas.planosvoo.application.usecase;

import com.pas.planosvoo.application.port.in.ValidarPlanoVooUseCase;
import com.pas.planosvoo.application.port.out.persistence.PlanoVooPersistencePort;
import com.pas.planosvoo.application.port.out.persistence.ReservaAeroviaPersistencePort;
import com.pas.planosvoo.application.port.out.persistence.ReservaVagaPersistencePort;
import com.pas.planosvoo.domain.model.PlanoVoo;
import com.pas.planosvoo.domain.exception.RecursoNaoEncontradoException;
import com.pas.planosvoo.domain.service.ResultadoValidacao;
import com.pas.planosvoo.domain.service.ValidadorPlanoVooService;
import com.pas.planosvoo.domain.service.VerificadorDisponibilidadeRecursos;
import com.pas.planosvoo.domain.vo.SlotHorario;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ValidarPlanoVooService implements ValidarPlanoVooUseCase {

    private final PlanoVooPersistencePort planoVooPort;
    private final ReservaAeroviaPersistencePort reservaAeroviaPort;
    private final ReservaVagaPersistencePort reservaVagaPort;
    private final ValidadorPlanoVooService validadorDominio;

    public ValidarPlanoVooService(PlanoVooPersistencePort planoVooPort,
                                  ReservaAeroviaPersistencePort reservaAeroviaPort,
                                  ReservaVagaPersistencePort reservaVagaPort,
                                  ValidadorPlanoVooService validadorDominio) {
        this.planoVooPort = planoVooPort;
        this.reservaAeroviaPort = reservaAeroviaPort;
        this.reservaVagaPort = reservaVagaPort;
        this.validadorDominio = validadorDominio;
    }

    @Override
    @Transactional(readOnly = true)
    public ResultadoValidacao executar(String username, UUID planoId) {
        PlanoVoo plano = planoVooPort.buscarPorId(planoId)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Plano de voo nao encontrado: " + planoId));
        plano.garantirProprietario(username);
        plano.garantirEditavel();

        VerificadorDisponibilidadeRecursos verificador = new VerificadorDisponibilidadeRecursos() {
            @Override
            public boolean aeroviaOcupada(String aeroviaId, int altitudePes, SlotHorario slot) {
                return reservaAeroviaPort.existeReserva(aeroviaId, altitudePes, slot);
            }

            @Override
            public boolean vagaOcupada(String aeroportoCodigo, int numeroVaga, SlotHorario slot) {
                return reservaVagaPort.existeReserva(aeroportoCodigo, numeroVaga, slot);
            }
        };

        return validadorDominio.validar(plano, verificador);
    }
}
