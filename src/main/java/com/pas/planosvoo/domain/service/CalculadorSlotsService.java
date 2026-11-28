package com.pas.planosvoo.domain.service;

import com.pas.planosvoo.domain.exception.DominioException;
import com.pas.planosvoo.domain.vo.SlotHorario;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class CalculadorSlotsService {

    public List<SlotHorario> calcularSlots(LocalDateTime inicio, LocalDateTime fim) {
        Objects.requireNonNull(inicio, "O horário inicial é obrigatório.");
        Objects.requireNonNull(fim, "O horário final é obrigatório.");
        if (!fim.isAfter(inicio)) {
            throw new DominioException("O horário final (" + fim + ") deve ser posterior ao inicial (" + inicio + ").");
        }

        LocalDateTime cursor = inicio.truncatedTo(ChronoUnit.HOURS);
        LocalDateTime ultimoSlotInicio = fim.equals(fim.truncatedTo(ChronoUnit.HOURS))
                ? fim.minusHours(1)
                : fim.truncatedTo(ChronoUnit.HOURS);

        List<SlotHorario> slots = new ArrayList<>();
        while (!cursor.isAfter(ultimoSlotInicio)) {
            slots.add(new SlotHorario(cursor.toLocalDate(), cursor.getHour()));
            cursor = cursor.plusHours(1);
        }
        return slots;
    }
}
