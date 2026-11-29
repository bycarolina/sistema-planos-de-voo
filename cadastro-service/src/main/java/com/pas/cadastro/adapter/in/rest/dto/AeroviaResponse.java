package com.pas.cadastro.adapter.in.rest.dto;

import com.pas.cadastro.domain.model.Aerovia;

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
