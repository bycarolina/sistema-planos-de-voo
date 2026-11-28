package com.pas.planosvoo.domain.vo;

import com.pas.planosvoo.domain.entities.Aerovia;
import com.pas.planosvoo.domain.enums.TipoPassagem;
import com.pas.planosvoo.domain.exception.DominioException;
import java.time.LocalDateTime;
import java.util.Objects;

public record Trecho(
        int ordem,
        Aerovia aerovia,
        int altitudePes,
        LocalDateTime horarioEntrada,
        LocalDateTime horarioChegada,
        TipoPassagem tipoPassagem,
        Integer vagaPretendida,
        int tempoPermanenciaMinutos
) {
    public Trecho {
        if (ordem < 1) {
            throw new DominioException("A ordem do trecho deve ser maior ou igual a 1.");
        }
        Objects.requireNonNull(aerovia, "A aerovia do trecho é obrigatória.");
        Objects.requireNonNull(horarioEntrada, "O horário de entrada do trecho é obrigatório.");
        Objects.requireNonNull(horarioChegada, "O horário de chegada do trecho é obrigatório.");
        Objects.requireNonNull(tipoPassagem, "O tipo de passagem no destino do trecho é obrigatório.");

        if (tipoPassagem == TipoPassagem.SOBREVOO) {
            if (vagaPretendida != null) {
                throw new DominioException("Trecho " + ordem + " com sobrevoo não deve informar vaga pretendida.");
            }
            if (tempoPermanenciaMinutos != 0) {
                throw new DominioException("Trecho " + ordem + " com sobrevoo deve ter tempo de permanência igual a zero.");
            }
        } else {
            if (vagaPretendida == null || vagaPretendida < 1) {
                throw new DominioException("Trecho " + ordem + " com pouso deve informar uma vaga pretendida válida (>= 1).");
            }
            if (tempoPermanenciaMinutos <= 0) {
                throw new DominioException("Trecho " + ordem + " com pouso deve ter tempo de permanência positivo em minutos.");
            }
        }
    }

    public LocalDateTime horarioSaidaAeroportoDestino() {
        return tipoPassagem == TipoPassagem.POUSO
                ? horarioChegada.plusMinutes(tempoPermanenciaMinutos)
                : horarioChegada;
    }
}
