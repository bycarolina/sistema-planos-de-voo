package com.pas.planosvoo.application.dto;

import java.time.LocalDateTime;
import java.util.List;

public record DisponibilidadeAeroviaOutput(
        String aeroviaId,
        String origem,
        String destino,
        LocalDateTime inicio,
        LocalDateTime fim,
        List<String> slotsConsultados,
        List<Integer> altitudesDisponiveis,
        List<Integer> altitudesOcupadas
) {}
