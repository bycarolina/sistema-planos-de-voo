package com.pas.planosvoo.adapter.in.rest.dto;

import com.pas.planosvoo.domain.entities.Aeroporto;

public record AeroportoResponse(
        String codigo,
        String nome,
        int totalVagas
) {
    public static AeroportoResponse from(Aeroporto aeroporto) {
        return new AeroportoResponse(
                aeroporto.getCodigo(),
                aeroporto.getNome(),
                aeroporto.getTotalVagas()
        );
    }
}
