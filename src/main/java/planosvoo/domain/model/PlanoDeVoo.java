
package planosvoo.domain.model;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class PlanoDeVoo {

    private final Long identificador;
    private Piloto piloto;
    private Aeronave aeronave;
    private Aeroporto origem;
    private Aeroporto destino;
    private LocalDateTime dataHoraPartida;
    private SituacaoPlano situacao;
    private final List<Trecho> trechos;

    public PlanoDeVoo(
        Long identificador,
        Piloto piloto,
        Aeronave aeronave,
        Aeroporto origem,
        Aeroporto destino,
        LocalDateTime dataHoraPartida
    ) {
        if (identificador == null || identificador <= 0) {
            throw new IllegalArgumentException(
                "O identificador deve ser positivo."
            );
        }

        if (piloto == null || aeronave == null
                || origem == null || destino == null
                || dataHoraPartida == null) {
            throw new IllegalArgumentException(
                "Todos os dados do plano são obrigatórios."
            );
        }

        this.identificador = identificador;
        this.piloto = piloto;
        this.aeronave = aeronave;
        this.origem = origem;
        this.destino = destino;
        this.dataHoraPartida = dataHoraPartida;
        this.situacao = SituacaoPlano.EM_EDICAO;
        this.trechos = new ArrayList<>();
    }

    public void adicionarTrecho(Trecho trecho) {
        verificarEmEdicao();

        if (trecho == null) {
            throw new IllegalArgumentException(
                "O trecho não pode ser nulo."
            );
        }

        trechos.add(trecho);
    }

    public void substituirPercurso(List<Trecho> novoPercurso) {
        verificarEmEdicao();

        if (novoPercurso == null
                || novoPercurso.stream().anyMatch(t -> t == null)) {
            throw new IllegalArgumentException(
                "O percurso não pode conter trechos nulos."
            );
        }

        trechos.clear();
        trechos.addAll(novoPercurso);
    }

    public void editar(
        Piloto piloto,
        Aeronave aeronave,
        Aeroporto origem,
        Aeroporto destino,
        LocalDateTime dataHoraPartida
    ) {
        verificarEmEdicao();

        if (piloto == null || aeronave == null
                || origem == null || destino == null
                || dataHoraPartida == null) {
            throw new IllegalArgumentException(
                "Todos os dados do plano são obrigatórios."
            );
        }

        this.piloto = piloto;
        this.aeronave = aeronave;
        this.origem = origem;
        this.destino = destino;
        this.dataHoraPartida = dataHoraPartida;

        // O percurso anterior pode não ser mais válido.
        this.trechos.clear();
    }

    public void aprovar() {
        verificarEmEdicao();
        this.situacao = SituacaoPlano.APROVADO;
    }

    public void abandonar() {
        verificarEmEdicao();
        this.situacao = SituacaoPlano.ABANDONADO;
    }

    public void cancelar(LocalDateTime agora) {
        if (situacao != SituacaoPlano.APROVADO) {
            throw new IllegalStateException(
                "Somente planos aprovados podem ser cancelados."
            );
        }

        if (agora == null || !dataHoraPartida.isAfter(agora)) {
            throw new IllegalStateException(
                "Não é possível cancelar um plano cuja partida já ocorreu."
            );
        }

        this.situacao = SituacaoPlano.CANCELADO;
    }

    private void verificarEmEdicao() {
        if (situacao != SituacaoPlano.EM_EDICAO) {
            throw new IllegalStateException(
                "Somente planos em edição podem ser modificados."
            );
        }
    }

    public Long getIdentificador() {
        return identificador;
    }

    public Piloto getPiloto() {
        return piloto;
    }

    public Aeronave getAeronave() {
        return aeronave;
    }

    public Aeroporto getOrigem() {
        return origem;
    }

    public Aeroporto getDestino() {
        return destino;
    }

    public LocalDateTime getDataHoraPartida() {
        return dataHoraPartida;
    }

    public SituacaoPlano getSituacao() {
        return situacao;
    }

    public List<Trecho> getTrechos() {
        return Collections.unmodifiableList(trechos);
    }
}
