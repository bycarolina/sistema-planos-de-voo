package com.pas.planosvoo.adapter.in.rest.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;

public record AeroviaRequest(
        @Schema(example = "R9", description = "Identificador único e imutável da aerovia")
        @NotBlank(message = "O identificador da aerovia é obrigatório.") String identificador,

        @Schema(example = "GRU", description = "Código do aeroporto de origem")
        @NotBlank(message = "O código do aeroporto de origem é obrigatório.") String origemCodigo,

        @Schema(example = "BSB", description = "Código do aeroporto de destino")
        @NotBlank(message = "O código do aeroporto de destino é obrigatório.") String destinoCodigo,

        @Schema(example = "873", description = "Distância orientada em quilômetros")
        @Positive(message = "A distância em km deve ser positiva.") double distanciaKm
) {}
