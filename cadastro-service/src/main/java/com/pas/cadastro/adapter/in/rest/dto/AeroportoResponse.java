package com.pas.cadastro.adapter.in.rest.dto;

import com.pas.cadastro.domain.model.Aeroporto;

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
