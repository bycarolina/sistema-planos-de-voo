package com.pas.cadastro.adapter.in.rest.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;

public record AeroportoRequest(
        @Schema(example = "BSB", description = "Codigo IATA/ICAO unico do aeroporto")
        @NotBlank(message = "O codigo do aeroporto e obrigatorio.") String codigo,

        @Schema(example = "Aeroporto Internacional de Brasilia", description = "Nome completo do aeroporto")
        @NotBlank(message = "O nome do aeroporto e obrigatorio.") String nome,

        @Schema(example = "48", description = "Quantidade total de vagas de estacionamento")
        @Positive(message = "O total de vagas deve ser positivo.") int totalVagas
) {}
