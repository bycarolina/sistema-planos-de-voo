package com.pas.planosvoo.adapter.in.rest.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;

public record AeroportoRequest(
        @Schema(example = "BSB", description = "Código IATA/ICAO único do aeroporto")
        @NotBlank(message = "O código do aeroporto é obrigatório.") String codigo,

        @Schema(example = "Aeroporto Internacional de Brasília", description = "Nome completo do aeroporto")
        @NotBlank(message = "O nome do aeroporto é obrigatório.") String nome,

        @Schema(example = "48", description = "Quantidade total de vagas de estacionamento")
        @Positive(message = "O total de vagas deve ser positivo.") int totalVagas
) {}
