package com.pas.planosvoo.adapter.out.http.dto;

public record AeroportoResponse(
        String codigo,
        String nome,
        int totalVagas
) {}