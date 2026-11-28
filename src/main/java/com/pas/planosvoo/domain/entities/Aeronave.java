package com.pas.planosvoo.domain.entities;

import com.pas.planosvoo.domain.exception.DominioException;
import com.pas.planosvoo.domain.policy.RegraOperacaoAeronave;
import java.util.Objects;

public abstract class Aeronave {
    private static final double FATOR_AUTONOMIA_SEGURA = 0.85;

    private final String prefixo;
    private final double velocidadeCruzeiroKmh;
    private final double autonomiaNominalKm;

    protected Aeronave(String prefixo, double velocidadeCruzeiroKmh, double autonomiaNominalKm) {
        if (prefixo == null || prefixo.isBlank()) {
            throw new DominioException("O prefixo da aeronave é obrigatório.");
        }
        if (velocidadeCruzeiroKmh <= 0) {
            throw new DominioException("A velocidade de cruzeiro deve ser positiva.");
        }
        if (autonomiaNominalKm <= 0) {
            throw new DominioException("A autonomia nominal deve ser positiva.");
        }
        this.prefixo = prefixo.trim().toUpperCase();
        this.velocidadeCruzeiroKmh = velocidadeCruzeiroKmh;
        this.autonomiaNominalKm = autonomiaNominalKm;
    }

    public double autonomiaSeguraKm() {
        return autonomiaNominalKm * FATOR_AUTONOMIA_SEGURA;
    }

    public abstract RegraOperacaoAeronave getRegraOperacao();

    public abstract String getTipoCategoria();

    public String getPrefixo() { return prefixo; }
    public double getVelocidadeCruzeiroKmh() { return velocidadeCruzeiroKmh; }
    public double getAutonomiaNominalKm() { return autonomiaNominalKm; }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Aeronave aeronave)) return false;
        return Objects.equals(prefixo, aeronave.prefixo);
    }

    @Override
    public int hashCode() {
        return Objects.hash(prefixo);
    }
}
