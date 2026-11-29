package com.pas.planosvoo.adapter.in.rest.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;

public record PilotoRequest(
        @Schema(example = "PIL-004", description = "Identificador unico do piloto")
        @NotBlank(message = "O identificador do piloto e obrigatorio.") String identificador,

        @Schema(example = "Comandante Lucas Andrade", description = "Nome completo do piloto")
        @NotBlank(message = "O nome do piloto e obrigatorio.") String nome
) {}
