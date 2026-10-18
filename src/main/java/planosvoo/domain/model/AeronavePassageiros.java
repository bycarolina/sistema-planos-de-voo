
package planosvoo.domain.model;

import java.time.LocalDateTime;

public class AeronavePassageiros extends Aeronave {

    private final String companhiaAerea;
    private final int capacidadePassageiros;

    public AeronavePassageiros(
        String prefixo,
        double velocidadeCruzeiro,
        double autonomia,
        String companhiaAerea,
        int capacidadePassageiros
    ) {
        super(prefixo, velocidadeCruzeiro, autonomia);

        if (companhiaAerea == null
                || companhiaAerea.isBlank()) {
            throw new IllegalArgumentException(
                "A companhia aérea é obrigatória."
            );
        }

        if (capacidadePassageiros <= 0) {
            throw new IllegalArgumentException(
                "A capacidade deve ser positiva."
            );
        }

        this.companhiaAerea = companhiaAerea;
        this.capacidadePassageiros = capacidadePassageiros;
    }

    public String getCompanhiaAerea() {
        return companhiaAerea;
    }

    public int getCapacidadePassageiros() {
        return capacidadePassageiros;
    }

    @Override
    public boolean podeOperar(
        int altitude,
        LocalDateTime inicio,
        LocalDateTime fim
    ) {
        return altitudeNaFaixa(altitude)
            && altitude >= 28000
            && inicio != null
            && fim != null
            && fim.isAfter(inicio);
    }
}
