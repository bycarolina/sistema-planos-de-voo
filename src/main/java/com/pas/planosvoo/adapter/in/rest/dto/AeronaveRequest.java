package com.pas.planosvoo.adapter.in.rest.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;

public record AeronaveRequest(
        @Schema(example = "PT-XYZ", description = "Prefixo unico da aeronave")
        @NotBlank(message = "O prefixo da aeronave e obrigatorio.") String prefixo,

        @Schema(example = "PARTICULAR", description = "Categoria: PARTICULAR, COMERCIAL_PASSAGEIROS ou COMERCIAL_CARGA")
        @NotBlank(message = "A categoria e obrigatoria (PARTICULAR, COMERCIAL_PASSAGEIROS, COMERCIAL_CARGA).") String categoria,

        @Schema(example = "450.0", description = "Velocidade de cruzeiro em km/h")
        @Positive(message = "A velocidade de cruzeiro deve ser positiva.") double velocidadeCruzeiroKmh,

        @Schema(example = "1500.0", description = "Autonomia nominal em km (margem segura de 85% aplicada automaticamente)")
        @Positive(message = "A autonomia nominal deve ser positiva.") double autonomiaNominalKm,

        @Schema(example = "AeroManutencao Sul Ltda", description = "Obrigatorio quando categoria = PARTICULAR")
        String empresaManutencao,

        @Schema(example = "VoeBrasil Linhas Aereas", description = "Obrigatorio quando categoria = COMERCIAL_PASSAGEIROS ou COMERCIAL_CARGA")
        String companhiaAerea,

        @Schema(example = "180", description = "Obrigatorio quando categoria = COMERCIAL_PASSAGEIROS")
        Integer capacidadePassageiros,

        @Schema(example = "45.5", description = "Obrigatorio quando categoria = COMERCIAL_CARGA")
        Double capacidadeCargaToneladas
) {}
