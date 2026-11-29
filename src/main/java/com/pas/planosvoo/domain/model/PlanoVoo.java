package com.pas.planosvoo.domain.model;

import com.pas.planosvoo.domain.enums.SituacaoPlano;
import com.pas.planosvoo.domain.exception.AcessoNegadoException;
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
    private final String criador;
    private Piloto piloto;
    private Aeronave aeronave;
    private Aeroporto origem;
    private Aeroporto destino;
    private LocalDateTime dataHoraPartida;
    private SituacaoPlano situacao;
    private final List<Trecho> trechos;

    public PlanoVoo(UUID id, String criador, Piloto piloto, Aeronave aeronave, Aeroporto origem,
                    Aeroporto destino, LocalDateTime dataHoraPartida) {
        this(id, criador, piloto, aeronave, origem, destino, dataHoraPartida, SituacaoPlano.EM_EDICAO, List.of());
    }

    public PlanoVoo(UUID id, String criador, Piloto piloto, Aeronave aeronave, Aeroporto origem,
                    Aeroporto destino, LocalDateTime dataHoraPartida,
                    SituacaoPlano situacao, List<Trecho> trechosIniciais) {
        this.id = Objects.requireNonNullElseGet(id, UUID::randomUUID);
        if (criador == null || criador.isBlank()) {
            throw new DominioException("O criador do plano e obrigatorio.");
        }
        this.criador = criador.trim();
        this.piloto = Objects.requireNonNull(piloto, "O piloto e obrigatorio.");
        this.aeronave = Objects.requireNonNull(aeronave, "A aeronave e obrigatoria.");
        this.origem = Objects.requireNonNull(origem, "O aeroporto de origem e obrigatorio.");
        this.destino = Objects.requireNonNull(destino, "O aeroporto de destino e obrigatorio.");
        this.dataHoraPartida = Objects.requireNonNull(dataHoraPartida, "A data/hora de partida e obrigatoria.");
        this.situacao = Objects.requireNonNull(situacao, "A situacao do plano e obrigatoria.");
        this.trechos = new ArrayList<>(Objects.requireNonNullElse(trechosIniciais, List.of()));
    }

    public void atualizarDadosBasicos(Piloto piloto, Aeronave aeronave, Aeroporto origem,
                                      Aeroporto destino, LocalDateTime dataHoraPartida) {
        garantirEditavel();
        this.piloto = Objects.requireNonNull(piloto, "O piloto e obrigatorio.");
        this.aeronave = Objects.requireNonNull(aeronave, "A aeronave e obrigatoria.");
        this.origem = Objects.requireNonNull(origem, "O aeroporto de origem e obrigatorio.");
        this.destino = Objects.requireNonNull(destino, "O aeroporto de destino e obrigatorio.");
        this.dataHoraPartida = Objects.requireNonNull(dataHoraPartida, "A data/hora de partida e obrigatoria.");
    }

    public void definirPercurso(List<Trecho> novosTrechos) {
        garantirEditavel();
        Objects.requireNonNull(novosTrechos, "A lista de trechos nao pode ser nula.");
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
        Objects.requireNonNull(instanteAtual, "O instante atual e obrigatorio para verificar cancelamento.");
        if (this.situacao != SituacaoPlano.APROVADO) {
            throw new DominioException("Somente planos APROVADOS podem ser cancelados. Situacao atual: " + situacao);
        }
        if (!this.dataHoraPartida.isAfter(instanteAtual)) {
            throw new DominioException("Nao e possivel cancelar um plano cuja partida ja ocorreu.");
        }
        this.situacao = SituacaoPlano.CANCELADO;
    }

    public void garantirEditavel() {
        if (this.situacao != SituacaoPlano.EM_EDICAO) {
            throw new DominioException("Somente planos EM_EDICAO podem ser alterados, validados, aprovados ou abandonados. Situacao atual: " + situacao);
        }
    }

    public UUID getId() { return id; }
    public String getCriador() { return criador; }
    public Piloto getPiloto() { return piloto; }
    public Aeronave getAeronave() { return aeronave; }
    public Aeroporto getOrigem() { return origem; }
    public Aeroporto getDestino() { return destino; }
    public LocalDateTime getDataHoraPartida() { return dataHoraPartida; }
    public SituacaoPlano getSituacao() { return situacao; }
    public List<Trecho> getTrechos() { return Collections.unmodifiableList(trechos); }

    public void garantirProprietario(String username) {
        if (!criador.equals(username)) {
            throw new AcessoNegadoException(
                    "O usuario nao possui acesso a este plano de voo.");
        }
    }
}
