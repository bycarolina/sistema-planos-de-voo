
package planosvoo.application.services;

import java.time.LocalDateTime;
import java.util.List;

import planosvoo.application.ports.out.PlanoDeVooRepositoryPort;
import planosvoo.domain.model.Aeronave;
import planosvoo.domain.model.Aeroporto;
import planosvoo.domain.model.Piloto;
import planosvoo.domain.model.PlanoDeVoo;
import planosvoo.domain.model.SituacaoPlano;
import planosvoo.domain.model.Trecho;

public class GerenciarPlanoService {

    private final PlanoDeVooRepositoryPort planoRepository;

    public GerenciarPlanoService(
        PlanoDeVooRepositoryPort planoRepository
    ) {
        if (planoRepository == null) {
            throw new IllegalArgumentException(
                "O repositório de planos é obrigatório."
            );
        }

        this.planoRepository = planoRepository;
    }

    public PlanoDeVoo criar(
        Long identificador,
        Piloto piloto,
        Aeronave aeronave,
        Aeroporto origem,
        Aeroporto destino,
        LocalDateTime partida
    ) {
        PlanoDeVoo plano = new PlanoDeVoo(
            identificador,
            piloto,
            aeronave,
            origem,
            destino,
            partida
        );

        return planoRepository.salvar(plano);
    }

    public PlanoDeVoo editar(
        Long identificador,
        Piloto piloto,
        Aeronave aeronave,
        Aeroporto origem,
        Aeroporto destino,
        LocalDateTime partida
    ) {
        PlanoDeVoo plano = buscarObrigatorio(identificador);

        plano.editar(
            piloto,
            aeronave,
            origem,
            destino,
            partida
        );

        return planoRepository.salvar(plano);
    }

    public PlanoDeVoo definirPercurso(
        Long identificador,
        List<Trecho> trechos
    ) {
        PlanoDeVoo plano = buscarObrigatorio(identificador);

        plano.substituirPercurso(trechos);

        return planoRepository.salvar(plano);
    }

    public PlanoDeVoo abandonar(Long identificador) {
        PlanoDeVoo plano = buscarObrigatorio(identificador);

        plano.abandonar();

        return planoRepository.salvar(plano);
    }

    public PlanoDeVoo consultar(Long identificador) {
        return buscarObrigatorio(identificador);
    }

    public List<PlanoDeVoo> listarTodos() {
        return planoRepository.listarTodos();
    }

    public List<PlanoDeVoo> listarEmEdicao() {
        return planoRepository.buscarPorSituacao(
            SituacaoPlano.EM_EDICAO
        );
    }

    private PlanoDeVoo buscarObrigatorio(Long identificador) {
        return planoRepository.buscarPorId(identificador)
            .orElseThrow(() -> new IllegalArgumentException(
                "Plano de voo não encontrado: " + identificador
            ));
    }
}
