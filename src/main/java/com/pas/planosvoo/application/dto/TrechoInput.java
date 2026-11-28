package com.pas.planosvoo.application.dto;

import com.pas.planosvoo.domain.enums.TipoPassagem;
import java.time.LocalDateTime;

public record TrechoInput(
        String aeroviaId,
        int altitudePes,
        LocalDateTime horarioEntrada,
        TipoPassagem tipoPassagem,
        Integer vagaPretendida,
        int tempoPermanenciaMinutos
) {}
