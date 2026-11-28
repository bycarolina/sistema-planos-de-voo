package com.pas.planosvoo.adapter.in.rest.dto;

import com.pas.planosvoo.domain.enums.TipoPassagem;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDateTime;

public record TrechoRequest(
        @Schema(example = "R8", description = "Identificador da aerovia percorrida neste trecho")
        @NotBlank(message = "O identificador da aerovia é obrigatório.") String aeroviaId,

        @Schema(example = "26000", description = "Altitude de voo em pés (25000 a 35000 em incrementos de 1000)")
        int altitudePes,

        @Schema(type = "string", example = "2026-12-15T15:00:00", description = "Horário previsto de entrada na aerovia")
        @NotNull(message = "O horário de entrada na aerovia é obrigatório.") LocalDateTime horarioEntrada,

        @Schema(example = "POUSO", description = "Operação no aeroporto de destino do trecho: SOBREVOO ou POUSO")
        @NotNull(message = "O tipo de passagem é obrigatório (SOBREVOO ou POUSO).") TipoPassagem tipoPassagem,

        @Schema(example = "4", description = "Número da vaga pretendida (obrigatório apenas se POUSO, null se SOBREVOO)")
        Integer vagaPretendida,

        @Schema(example = "45", description = "Tempo de permanência em minutos no aeroporto (0 se SOBREVOO)")
        int tempoPermanenciaMinutos
) {}
