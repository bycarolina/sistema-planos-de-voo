package com.pas.planosvoo.adapter.in.rest.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDateTime;

public record CriarPlanoVooRequest(
        @Schema(example = "PIL-001", description = "Identificador do piloto")
        @NotBlank(message = "O identificador do piloto e obrigatorio.") String pilotoId,

        @Schema(example = "PT-ABC", description = "Prefixo da aeronave")
        @NotBlank(message = "O prefixo da aeronave e obrigatorio.") String aeronavePrefixo,

        @Schema(example = "FLN", description = "Codigo do aeroporto de origem")
        @NotBlank(message = "O codigo do aeroporto de origem e obrigatorio.") String origemCodigo,

        @Schema(example = "POA", description = "Codigo do aeroporto de destino")
        @NotBlank(message = "O codigo do aeroporto de destino e obrigatorio.") String destinoCodigo,

        @Schema(type = "string", example = "2026-12-15T15:00:00", description = "Data e hora previstas para partida (ISO-8601)")
        @NotNull(message = "A data e hora de partida sao obrigatorias.") LocalDateTime dataHoraPartida
) {}
