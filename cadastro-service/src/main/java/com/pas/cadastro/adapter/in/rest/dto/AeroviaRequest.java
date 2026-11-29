package com.pas.cadastro.adapter.in.rest.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;

public record AeroviaRequest(
        @Schema(example = "R9", description = "Identificador unico e imutavel da aerovia")
        @NotBlank(message = "O identificador da aerovia e obrigatorio.") String identificador,

        @Schema(example = "GRU", description = "Codigo do aeroporto de origem")
        @NotBlank(message = "O codigo do aeroporto de origem e obrigatorio.") String origemCodigo,

        @Schema(example = "BSB", description = "Codigo do aeroporto de destino")
        @NotBlank(message = "O codigo do aeroporto de destino e obrigatorio.") String destinoCodigo,

        @Schema(example = "873", description = "Distancia orientada em quilometros")
        @Positive(message = "A distancia em km deve ser positiva.") double distanciaKm
) {}
