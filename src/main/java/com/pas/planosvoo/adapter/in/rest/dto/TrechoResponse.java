package com.pas.planosvoo.adapter.in.rest.dto;

import com.pas.planosvoo.domain.enums.TipoPassagem;
import com.pas.planosvoo.domain.vo.Trecho;
import java.time.LocalDateTime;

public record TrechoResponse(
        int ordem,
        String aeroviaId,
        String origemCodigo,
        String destinoCodigo,
        double distanciaKm,
        int altitudePes,
        LocalDateTime horarioEntrada,
        LocalDateTime horarioChegada,
        TipoPassagem tipoPassagem,
        Integer vagaPretendida,
        int tempoPermanenciaMinutos,
        LocalDateTime horarioSaidaAeroportoDestino
) {
    public static TrechoResponse from(Trecho t) {
        return new TrechoResponse(
                t.ordem(),
                t.aerovia().getIdentificador(),
                t.aerovia().getOrigem().getCodigo(),
                t.aerovia().getDestino().getCodigo(),
                t.aerovia().getDistanciaKm(),
                t.altitudePes(),
                t.horarioEntrada(),
                t.horarioChegada(),
                t.tipoPassagem(),
                t.vagaPretendida(),
                t.tempoPermanenciaMinutos(),
                t.horarioSaidaAeroportoDestino()
        );
    }
}
