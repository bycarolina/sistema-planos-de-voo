package com.pas.planosvoo.adapter.in.rest.dto;

import com.pas.planosvoo.domain.entities.Aerovia;

public record AeroviaResponse(
        String identificador,
        String origemCodigo,
        String origemNome,
        String destinoCodigo,
        String destinoNome,
        double distanciaKm
) {
    public static AeroviaResponse from(Aerovia a) {
        return new AeroviaResponse(
                a.getIdentificador(),
                a.getOrigem().getCodigo(),
                a.getOrigem().getNome(),
                a.getDestino().getCodigo(),
                a.getDestino().getNome(),
                a.getDistanciaKm()
        );
    }
}
