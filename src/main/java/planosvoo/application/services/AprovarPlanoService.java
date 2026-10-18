package planosvoo.application.services;

import java.util.List;

import planosvoo.application.ports.out.PlanoDeVooRepositoryPort;
import planosvoo.application.ports.out.ReservaAeroviaRepositoryPort;
import planosvoo.application.ports.out.ReservaVagaRepositoryPort;
import planosvoo.application.ports.out.TransacaoPlanoPort;
import planosvoo.domain.model.PlanoDeVoo;
import planosvoo.domain.model.SituacaoPlano;

public class AprovarPlanoService {

    private final PlanoDeVooRepositoryPort planos;
    private final ReservaAeroviaRepositoryPort reservasAerovias;
    private final ReservaVagaRepositoryPort reservasVagas;
    private final ValidarPlanoService validacao;
    private final ConsultarDisponibilidadeService disponibilidade;
    private final GerarReservasService gerador;
    private final TransacaoPlanoPort transacao;

    public AprovarPlanoService(
        PlanoDeVooRepositoryPort planos,
        ReservaAeroviaRepositoryPort reservasAerovias,
        ReservaVagaRepositoryPort reservasVagas,
        ValidarPlanoService validacao,
        ConsultarDisponibilidadeService disponibilidade,
        GerarReservasService gerador,
        TransacaoPlanoPort transacao
    ) {
        this.planos = planos;
        this.reservasAerovias = reservasAerovias;
        this.reservasVagas = reservasVagas;
        this.validacao = validacao;
        this.disponibilidade = disponibilidade;
        this.gerador = gerador;
        this.transacao = transacao;
    }

    public void aprovar(Long identificadorPlano) {
        transacao.executar(() -> {
            PlanoDeVoo plano = planos.buscarPorId(identificadorPlano)
                .orElseThrow(() -> new IllegalArgumentException(
                    "Plano de voo não encontrado: " + identificadorPlano
                ));

            if (plano.getSituacao() != SituacaoPlano.EM_EDICAO) {
                throw new IllegalStateException(
                    "Somente planos em edição podem ser aprovados."
                );
            }

            List<String> erros = validacao.validar(plano);

            if (!erros.isEmpty()) {
                throw new IllegalStateException(
                    "Plano inválido: " + String.join("; ", erros)
                );
            }

            List<String> conflitos =
                disponibilidade.verificarConflitos(plano);

            if (!conflitos.isEmpty()) {
                throw new IllegalStateException(
                    "Recursos indisponíveis: "
                        + String.join("; ", conflitos)
                );
            }

            reservasAerovias.salvarTodas(
                gerador.gerarReservasAerovias(plano)
            );

            reservasVagas.salvarTodas(
                gerador.gerarReservasVagas(plano)
            );

            plano.aprovar();
            planos.salvar(plano);
        });
    }
}