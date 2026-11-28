package com.pas.planosvoo.application.dto;

public record CadastrarAeronaveCommand(
        String prefixo,
        String categoria,
        double velocidadeCruzeiroKmh,
        double autonomiaNominalKm,
        String empresaManutencao,
        String companhiaAerea,
        Integer capacidadePassageiros,
        Double capacidadeCargaToneladas
) {}
