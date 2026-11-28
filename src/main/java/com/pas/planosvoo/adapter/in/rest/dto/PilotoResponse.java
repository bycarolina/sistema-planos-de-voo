package com.pas.planosvoo.adapter.in.rest.dto;

import com.pas.planosvoo.domain.entities.Piloto;

public record PilotoResponse(
        String identificador,
        String nome
) {
    public static PilotoResponse from(Piloto piloto) {
        return new PilotoResponse(piloto.getIdentificador(), piloto.getNome());
    }
}
