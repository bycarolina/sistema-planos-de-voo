package planosvoo.application.services;

import java.time.LocalDateTime;

import planosvoo.application.ports.out.PlanoDeVooRepositoryPort;
import planosvoo.application.ports.out.ReservaAeroviaRepositoryPort;
import planosvoo.application.ports.out.ReservaVagaRepositoryPort;
import planosvoo.application.ports.out.TransacaoPlanoPort;
import planosvoo.domain.model.PlanoDeVoo;

public class CancelarPlanoService {

    private final PlanoDeVooRepositoryPort planos;
    private final ReservaAeroviaRepositoryPort reservasAerovias;
    private final ReservaVagaRepositoryPort reservasVagas;
    private final TransacaoPlanoPort transacao;

    public CancelarPlanoService(
        PlanoDeVooRepositoryPort planos,
        ReservaAeroviaRepositoryPort reservasAerovias,
        ReservaVagaRepositoryPort reservasVagas,
        TransacaoPlanoPort transacao
    ) {
        this.planos = planos;
        this.reservasAerovias = reservasAerovias;
        this.reservasVagas = reservasVagas;
        this.transacao = transacao;
    }

    public void cancelar(
        Long identificadorPlano,
        LocalDateTime agora
    ) {
        transacao.executar(() -> {
            PlanoDeVoo plano = planos.buscarPorId(identificadorPlano)
                .orElseThrow(() -> new IllegalArgumentException(
                    "Plano de voo não encontrado: " + identificadorPlano
                ));

            plano.cancelar(agora);

            reservasAerovias.excluirPorPlano(identificadorPlano);
            reservasVagas.excluirPorPlano(identificadorPlano);

            planos.salvar(plano);
        });
    }
}