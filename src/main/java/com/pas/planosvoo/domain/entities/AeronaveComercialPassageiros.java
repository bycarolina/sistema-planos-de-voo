package com.pas.planosvoo.domain.entities;

import com.pas.planosvoo.domain.exception.DominioException;
import com.pas.planosvoo.domain.policy.RegraComercialPassageiros;
import com.pas.planosvoo.domain.policy.RegraOperacaoAeronave;

public class AeronaveComercialPassageiros extends Aeronave {
    private final String companhiaAerea;
    private final int capacidadePassageiros;

    public AeronaveComercialPassageiros(String prefixo, double velocidadeCruzeiroKmh, double autonomiaNominalKm,
                                        String companhiaAerea, int capacidadePassageiros) {
        super(prefixo, velocidadeCruzeiroKmh, autonomiaNominalKm);
        if (companhiaAerea == null || companhiaAerea.isBlank()) {
            throw new DominioException("A companhia aérea é obrigatória.");
        }
        if (capacidadePassageiros <= 0) {
            throw new DominioException("A capacidade de passageiros deve ser positiva.");
        }
        this.companhiaAerea = companhiaAerea.trim();
        this.capacidadePassageiros = capacidadePassageiros;
    }

    @Override
    public RegraOperacaoAeronave getRegraOperacao() {
        return new RegraComercialPassageiros();
    }

    @Override
    public String getTipoCategoria() {
        return "COMERCIAL_PASSAGEIROS";
    }

    public String getCompanhiaAerea() { return companhiaAerea; }
    public int getCapacidadePassageiros() { return capacidadePassageiros; }
}
