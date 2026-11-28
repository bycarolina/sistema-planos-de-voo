package com.pas.planosvoo.domain.entities;

import com.pas.planosvoo.domain.exception.DominioException;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.Objects;

public class Aerovia {
    private final String identificador;
    private final Aeroporto origem;
    private final Aeroporto destino;
    private final double distanciaKm;

    public Aerovia(String identificador, Aeroporto origem, Aeroporto destino, double distanciaKm) {
        if (identificador == null || identificador.isBlank()) {
            throw new DominioException("O identificador da aerovia é obrigatório.");
        }
        Objects.requireNonNull(origem, "O aeroporto de origem é obrigatório.");
        Objects.requireNonNull(destino, "O aeroporto de destino é obrigatório.");
        if (origem.equals(destino)) {
            throw new DominioException("Origem e destino da aerovia devem ser diferentes.");
        }
        if (distanciaKm <= 0) {
            throw new DominioException("A distância da aerovia deve ser positiva.");
        }
        this.identificador = identificador.trim().toUpperCase();
        this.origem = origem;
        this.destino = destino;
        this.distanciaKm = distanciaKm;
    }

    public Duration calcularDuracao(double velocidadeCruzeiroKmh) {
        if (velocidadeCruzeiroKmh <= 0) {
            throw new DominioException("Velocidade de cruzeiro deve ser positiva.");
        }
        long segundos = Math.round((distanciaKm / velocidadeCruzeiroKmh) * 3600.0);
        return Duration.ofSeconds(segundos);
    }

    public LocalDateTime calcularHorarioChegada(LocalDateTime entrada, double velocidadeCruzeiroKmh) {
        return entrada.plus(calcularDuracao(velocidadeCruzeiroKmh));
    }

    public String getIdentificador() { return identificador; }
    public Aeroporto getOrigem() { return origem; }
    public Aeroporto getDestino() { return destino; }
    public double getDistanciaKm() { return distanciaKm; }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Aerovia aerovia)) return false;
        return Objects.equals(identificador, aerovia.identificador);
    }

    @Override
    public int hashCode() {
        return Objects.hash(identificador);
    }
}
