package com.pas.planosvoo.adapter.out.http.dto;

public record AeroviaResponse(
        String identificador,
        String origemCodigo,
        String origemNome,
        String destinoCodigo,
        String destinoNome,
        double distanciaKm
) {}