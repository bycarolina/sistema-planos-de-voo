package com.pas.planosvoo.adapter.out.messaging;

import java.time.Instant;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

public record PlanoAprovadoEvent(
        UUID eventId,
        Instant occurredAt,
        int schemaVersion,
        UUID planoId,
        String criador,
        String pilotoId,
        String pilotoNome,
        AeronaveSnapshot aeronave,
        String origemCodigo,
        String destinoCodigo,
        LocalDateTime dataHoraPartida,
        List<TrechoSnapshot> trechos
) {
    public record AeronaveSnapshot(
            String prefixo,
            String categoria,
            double velocidadeCruzeiroKmh,
            double autonomiaNominalKm,
            String empresaManutencao,
            String companhiaAerea,
            Integer capacidadePassageiros,
            Double capacidadeCargaToneladas
    ) {}

    public record TrechoSnapshot(
            int ordem,
            String aeroviaId,
            String origemCodigo,
            String destinoCodigo,
            double distanciaKm,
            int altitudePes,
            LocalDateTime horarioEntrada,
            LocalDateTime horarioChegada,
            String tipoPassagem,
            Integer vagaPretendida,
            int tempoPermanenciaMinutos,
            LocalDateTime horarioSaida,
            List<SlotSnapshot> slotsAerovia,
            List<SlotSnapshot> slotsVaga
    ) {}

    public record SlotSnapshot(
            String data,
            int horaInicio
    ) {}
}