package com.pas.planosvoo.domain.service;

import java.util.List;

public record ResultadoValidacao(boolean valido, List<String> erros) {
    public static ResultadoValidacao sucesso() {
        return new ResultadoValidacao(true, List.of());
    }

    public static ResultadoValidacao falha(List<String> erros) {
        return new ResultadoValidacao(false, List.copyOf(erros));
    }
}
