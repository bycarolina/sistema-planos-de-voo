package com.pas.planosvoo.adapter.out.persistence.entity;

import com.pas.planosvoo.domain.enums.TipoPassagem;
import jakarta.persistence.*;
import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "trechos_plano_voo")
public class TrechoJpaEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "plano_voo_id", nullable = false)
    private PlanoVooJpaEntity planoVoo;

    @Column(nullable = false)
    private int ordem;

    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "aerovia_id", nullable = false)
    private AeroviaJpaEntity aerovia;

    @Column(name = "altitude_pes", nullable = false)
    private int altitudePes;

    @Column(name = "horario_entrada", nullable = false)
    private LocalDateTime horarioEntrada;

    @Column(name = "horario_chegada", nullable = false)
    private LocalDateTime horarioChegada;

    @Enumerated(EnumType.STRING)
    @Column(name = "tipo_passagem", nullable = false, length = 20)
    private TipoPassagem tipoPassagem;

    @Column(name = "vaga_pretendida")
    private Integer vagaPretendida;

    @Column(name = "tempo_permanencia_minutos", nullable = false)
    private int tempoPermanenciaMinutos;

    public TrechoJpaEntity() {}

    public UUID getId() { return id; }
    public void setId(UUID id) { this.id = id; }
    public PlanoVooJpaEntity getPlanoVoo() { return planoVoo; }
    public void setPlanoVoo(PlanoVooJpaEntity planoVoo) { this.planoVoo = planoVoo; }
    public int getOrdem() { return ordem; }
    public void setOrdem(int ordem) { this.ordem = ordem; }
    public AeroviaJpaEntity getAerovia() { return aerovia; }
    public void setAerovia(AeroviaJpaEntity aerovia) { this.aerovia = aerovia; }
    public int getAltitudePes() { return altitudePes; }
    public void setAltitudePes(int altitudePes) { this.altitudePes = altitudePes; }
    public LocalDateTime getHorarioEntrada() { return horarioEntrada; }
    public void setHorarioEntrada(LocalDateTime horarioEntrada) { this.horarioEntrada = horarioEntrada; }
    public LocalDateTime getHorarioChegada() { return horarioChegada; }
    public void setHorarioChegada(LocalDateTime horarioChegada) { this.horarioChegada = horarioChegada; }
    public TipoPassagem getTipoPassagem() { return tipoPassagem; }
    public void setTipoPassagem(TipoPassagem tipoPassagem) { this.tipoPassagem = tipoPassagem; }
    public Integer getVagaPretendida() { return vagaPretendida; }
    public void setVagaPretendida(Integer vagaPretendida) { this.vagaPretendida = vagaPretendida; }
    public int getTempoPermanenciaMinutos() { return tempoPermanenciaMinutos; }
    public void setTempoPermanenciaMinutos(int tempoPermanenciaMinutos) { this.tempoPermanenciaMinutos = tempoPermanenciaMinutos; }
}
