
package planosvoo.domain.model;

import java.time.LocalDateTime;
import java.time.LocalTime;

public class AeronaveCarga extends Aeronave {

    private final String companhiaAerea;
    private final double capacidadeToneladas;

    public AeronaveCarga(
        String prefixo,
        double velocidadeCruzeiro,
        double autonomia,
        String companhiaAerea,
        double capacidadeToneladas
    ) {
        super(prefixo, velocidadeCruzeiro, autonomia);

        if (companhiaAerea == null
                || companhiaAerea.isBlank()) {
            throw new IllegalArgumentException(
                "A companhia aérea é obrigatória."
            );
        }

        if (!Double.isFinite(capacidadeToneladas)
                || capacidadeToneladas <= 0) {
            throw new IllegalArgumentException(
                "A capacidade de carga deve ser positiva."
            );
        }

        this.companhiaAerea = companhiaAerea;
        this.capacidadeToneladas = capacidadeToneladas;
    }

    public String getCompanhiaAerea() {
        return companhiaAerea;
    }

    public double getCapacidadeToneladas() {
        return capacidadeToneladas;
    }

    @Override
    public boolean podeOperar(
        int altitude,
        LocalDateTime inicio,
        LocalDateTime fim
    ) {
        if (!altitudeNaFaixa(altitude)
                || inicio == null
                || fim == null
                || !fim.isAfter(inicio)) {
            return false;
        }

        LocalTime limite = LocalTime.of(6, 0);

        return inicio.toLocalDate().equals(fim.toLocalDate())
            && inicio.toLocalTime().isBefore(limite)
            && !fim.toLocalTime().isAfter(limite);
    }
}
