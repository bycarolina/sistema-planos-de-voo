package com.pas.planosvoo.application.dto;

import java.time.LocalDateTime;
import java.util.List;

public record DisponibilidadeAeroportoOutput(
        String aeroportoCodigo,
        String nome,
        int totalVagas,
        LocalDateTime inicio,
        LocalDateTime fim,
        List<String> slotsConsultados,
        List<Integer> vagasDisponiveis,
        List<Integer> vagasOcupadas
) {}
