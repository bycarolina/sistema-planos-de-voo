package com.pas.planosvoo.domain.entities;

import com.pas.planosvoo.domain.enums.SituacaoPlano;
import com.pas.planosvoo.domain.exception.DominioException;
import com.pas.planosvoo.domain.vo.Trecho;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

public class PlanoVoo {
    private final UUID id;
    private Piloto piloto;
    private Aeronave aeronave;
    private Aeroporto origem;
    private Aeroporto destino;
    private LocalDateTime dataHoraPartida;
    private SituacaoPlano situacao;
    private final List<Trecho> trechos;

    public PlanoVoo(UUID id, Piloto piloto, Aeronave aeronave, Aeroporto origem,
                    Aeroporto destino, LocalDateTime dataHoraPartida) {
        this(id, piloto, aeronave, origem, destino, dataHoraPartida, SituacaoPlano.EM_EDICAO, List.of());
    }

    public PlanoVoo(UUID id, Piloto piloto, Aeronave aeronave, Aeroporto origem,
                    Aeroporto destino, LocalDateTime dataHoraPartida,
                    SituacaoPlano situacao, List<Trecho> trechosIniciais) {
        this.id = Objects.requireNonNullElseGet(id, UUID::randomUUID);
        this.piloto = Objects.requireNonNull(piloto, "O piloto é obrigatório.");
        this.aeronave = Objects.requireNonNull(aeronave, "A aeronave é obrigatória.");
        this.origem = Objects.requireNonNull(origem, "O aeroporto de origem é obrigatório.");
        this.destino = Objects.requireNonNull(destino, "O aeroporto de destino é obrigatório.");
        this.dataHoraPartida = Objects.requireNonNull(dataHoraPartida, "A data/hora de partida é obrigatória.");
        this.situacao = Objects.requireNonNull(situacao, "A situação do plano é obrigatória.");
        this.trechos = new ArrayList<>(Objects.requireNonNullElse(trechosIniciais, List.of()));
    }

    public void atualizarDadosBasicos(Piloto piloto, Aeronave aeronave, Aeroporto origem,
                                      Aeroporto destino, LocalDateTime dataHoraPartida) {
        garantirEditavel();
        this.piloto = Objects.requireNonNull(piloto, "O piloto é obrigatório.");
        this.aeronave = Objects.requireNonNull(aeronave, "A aeronave é obrigatória.");
        this.origem = Objects.requireNonNull(origem, "O aeroporto de origem é obrigatório.");
        this.destino = Objects.requireNonNull(destino, "O aeroporto de destino é obrigatório.");
        this.dataHoraPartida = Objects.requireNonNull(dataHoraPartida, "A data/hora de partida é obrigatória.");
    }

    public void definirPercurso(List<Trecho> novosTrechos) {
        garantirEditavel();
        Objects.requireNonNull(novosTrechos, "A lista de trechos não pode ser nula.");
        this.trechos.clear();
        this.trechos.addAll(novosTrechos);
    }

    public void aprovar() {
        garantirEditavel();
        this.situacao = SituacaoPlano.APROVADO;
    }

    public void abandonar() {
        garantirEditavel();
        this.situacao = SituacaoPlano.ABANDONADO;
    }

    public void cancelar(LocalDateTime instanteAtual) {
        Objects.requireNonNull(instanteAtual, "O instante atual é obrigatório para verificar cancelamento.");
        if (this.situacao != SituacaoPlano.APROVADO) {
            throw new DominioException("Somente planos APROVADOS podem ser cancelados. Situação atual: " + situacao);
        }
        if (!this.dataHoraPartida.isAfter(instanteAtual)) {
            throw new DominioException("Não é possível cancelar um plano cuja partida já ocorreu.");
        }
        this.situacao = SituacaoPlano.CANCELADO;
    }

    public void garantirEditavel() {
        if (this.situacao != SituacaoPlano.EM_EDICAO) {
            throw new DominioException("Somente planos EM_EDICAO podem ser alterados, validados, aprovados ou abandonados. Situação atual: " + situacao);
        }
    }

    public UUID getId() { return id; }
    public Piloto getPiloto() { return piloto; }
    public Aeronave getAeronave() { return aeronave; }
    public Aeroporto getOrigem() { return origem; }
    public Aeroporto getDestino() { return destino; }
    public LocalDateTime getDataHoraPartida() { return dataHoraPartida; }
    public SituacaoPlano getSituacao() { return situacao; }
    public List<Trecho> getTrechos() { return Collections.unmodifiableList(trechos); }
}
