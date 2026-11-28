package com.pas.planosvoo.adapter.out.persistence.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "aerovias")
public class AeroviaJpaEntity {

    @Id
    @Column(length = 20)
    private String identificador;

    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "origem_codigo", nullable = false)
    private AeroportoJpaEntity origem;

    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "destino_codigo", nullable = false)
    private AeroportoJpaEntity destino;

    @Column(name = "distancia_km", nullable = false)
    private double distanciaKm;

    public AeroviaJpaEntity() {}

    public AeroviaJpaEntity(String identificador, AeroportoJpaEntity origem, AeroportoJpaEntity destino, double distanciaKm) {
        this.identificador = identificador;
        this.origem = origem;
        this.destino = destino;
        this.distanciaKm = distanciaKm;
    }

    public String getIdentificador() { return identificador; }
    public void setIdentificador(String identificador) { this.identificador = identificador; }
    public AeroportoJpaEntity getOrigem() { return origem; }
    public void setOrigem(AeroportoJpaEntity origem) { this.origem = origem; }
    public AeroportoJpaEntity getDestino() { return destino; }
    public void setDestino(AeroportoJpaEntity destino) { this.destino = destino; }
    public double getDistanciaKm() { return distanciaKm; }
    public void setDistanciaKm(double distanciaKm) { this.distanciaKm = distanciaKm; }
}
