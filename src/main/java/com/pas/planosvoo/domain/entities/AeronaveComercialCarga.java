package com.pas.planosvoo.domain.entities;

import com.pas.planosvoo.domain.exception.DominioException;
import com.pas.planosvoo.domain.policy.RegraComercialCarga;
import com.pas.planosvoo.domain.policy.RegraOperacaoAeronave;

public class AeronaveComercialCarga extends Aeronave {
    private final String companhiaAerea;
    private final double capacidadeCargaToneladas;

    public AeronaveComercialCarga(String prefixo, double velocidadeCruzeiroKmh, double autonomiaNominalKm,
                                  String companhiaAerea, double capacidadeCargaToneladas) {
        super(prefixo, velocidadeCruzeiroKmh, autonomiaNominalKm);
        if (companhiaAerea == null || companhiaAerea.isBlank()) {
            throw new DominioException("A companhia aérea é obrigatória.");
        }
        if (capacidadeCargaToneladas <= 0) {
            throw new DominioException("A capacidade de carga em toneladas deve ser positiva.");
        }
        this.companhiaAerea = companhiaAerea.trim();
        this.capacidadeCargaToneladas = capacidadeCargaToneladas;
    }

    @Override
    public RegraOperacaoAeronave getRegraOperacao() {
        return new RegraComercialCarga();
    }

    @Override
    public String getTipoCategoria() {
        return "COMERCIAL_CARGA";
    }

    public String getCompanhiaAerea() { return companhiaAerea; }
    public double getCapacidadeCargaToneladas() { return capacidadeCargaToneladas; }
}
