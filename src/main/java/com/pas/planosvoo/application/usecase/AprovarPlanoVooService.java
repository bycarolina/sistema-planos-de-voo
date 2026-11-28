package com.pas.planosvoo.application.usecase;

import com.pas.planosvoo.application.port.in.AprovarPlanoVooUseCase;
import com.pas.planosvoo.application.port.out.persistence.PlanoVooPersistencePort;
import com.pas.planosvoo.application.port.out.persistence.ReservaAeroviaPersistencePort;
import com.pas.planosvoo.application.port.out.persistence.ReservaVagaPersistencePort;
import com.pas.planosvoo.domain.model.PlanoVoo;
import com.pas.planosvoo.domain.exception.DominioException;
import com.pas.planosvoo.domain.exception.RecursoNaoEncontradoException;
import com.pas.planosvoo.domain.service.AlocadorRecursosService;
import com.pas.planosvoo.domain.service.ResultadoValidacao;
import com.pas.planosvoo.domain.service.ValidadorPlanoVooService;
import com.pas.planosvoo.domain.service.VerificadorDisponibilidadeRecursos;
import com.pas.planosvoo.domain.vo.SlotHorario;
import com.pas.planosvoo.application.port.out.messaging.PublicarPlanoAprovadoPort;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AprovarPlanoVooService implements AprovarPlanoVooUseCase {

    private final PlanoVooPersistencePort planoVooPort;
    private final ValidadorPlanoVooService validadorDominio;
    private final AlocadorRecursosService alocadorService;
    private final ReservaAeroviaPersistencePort reservaAeroviaPort;
    private final ReservaVagaPersistencePort reservaVagaPort;
    private final PublicarPlanoAprovadoPort publicacaoPort;

    public AprovarPlanoVooService(PlanoVooPersistencePort planoVooPort,
                                  ValidadorPlanoVooService validadorDominio,
                                  AlocadorRecursosService alocadorService,
                                  ReservaAeroviaPersistencePort reservaAeroviaPort,
                                  ReservaVagaPersistencePort reservaVagaPort,
                                  PublicarPlanoAprovadoPort publicacaoPort) {
        this.planoVooPort = planoVooPort;
        this.validadorDominio = validadorDominio;
        this.alocadorService = alocadorService;
        this.reservaAeroviaPort = reservaAeroviaPort;
        this.reservaVagaPort = reservaVagaPort;
        this.publicacaoPort = publicacaoPort;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public PlanoVoo executar(String username, UUID planoId) {
        PlanoVoo plano = planoVooPort.buscarPorId(planoId)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Plano de voo não encontrado: " + planoId));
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

        ResultadoValidacao resultado = validadorDominio.validar(plano, verificador);
        if (!resultado.valido()) {
            throw new DominioException("Plano de voo inválido para aprovação: " + String.join(" | ", resultado.erros()));
        }

        AlocadorRecursosService.ReservasGeradas reservas = alocadorService.gerarReservas(plano);
        reservaAeroviaPort.salvarTodas(reservas.aerovias());
        reservaVagaPort.salvarTodas(reservas.vagas());

        plano.aprovar();
        PlanoVoo aprovado = planoVooPort.salvar(plano);
        publicacaoPort.publicar(aprovado);
        return aprovado;
    }
}
