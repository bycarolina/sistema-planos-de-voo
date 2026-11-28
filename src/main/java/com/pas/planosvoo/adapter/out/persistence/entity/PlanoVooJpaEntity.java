package com.pas.planosvoo.adapter.out.persistence.entity;

import com.pas.planosvoo.domain.enums.SituacaoPlano;
import jakarta.persistence.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Entity
@Table(name = "planos_voo")
public class PlanoVooJpaEntity {

    @Id
    private UUID id;

    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "piloto_id", nullable = false)
    private PilotoJpaEntity piloto;

    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "aeronave_prefixo", nullable = false)
    private AeronaveJpaEntity aeronave;

    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "origem_codigo", nullable = false)
    private AeroportoJpaEntity origem;

    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "destino_codigo", nullable = false)
    private AeroportoJpaEntity destino;

    @Column(name = "data_hora_partida", nullable = false)
    private LocalDateTime dataHoraPartida;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private SituacaoPlano situacao;

    @OneToMany(mappedBy = "planoVoo", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.EAGER)
    @OrderBy("ordem ASC")
    private List<TrechoJpaEntity> trechos = new ArrayList<>();

    public PlanoVooJpaEntity() {}

    public UUID getId() { return id; }
    public void setId(UUID id) { this.id = id; }
    public PilotoJpaEntity getPiloto() { return piloto; }
    public void setPiloto(PilotoJpaEntity piloto) { this.piloto = piloto; }
    public AeronaveJpaEntity getAeronave() { return aeronave; }
    public void setAeronave(AeronaveJpaEntity aeronave) { this.aeronave = aeronave; }
    public AeroportoJpaEntity getOrigem() { return origem; }
    public void setOrigem(AeroportoJpaEntity origem) { this.origem = origem; }
    public AeroportoJpaEntity getDestino() { return destino; }
    public void setDestino(AeroportoJpaEntity destino) { this.destino = destino; }
    public LocalDateTime getDataHoraPartida() { return dataHoraPartida; }
    public void setDataHoraPartida(LocalDateTime dataHoraPartida) { this.dataHoraPartida = dataHoraPartida; }
    public SituacaoPlano getSituacao() { return situacao; }
    public void setSituacao(SituacaoPlano situacao) { this.situacao = situacao; }
    public List<TrechoJpaEntity> getTrechos() { return trechos; }
    public void setTrechos(List<TrechoJpaEntity> trechos) { this.trechos = trechos; }
}
