package com.pas.planosvoo.domain.vo;

import com.pas.planosvoo.domain.exception.DominioException;
import java.time.LocalDate;
import java.util.Objects;

public record SlotHorario(LocalDate data, int horaInicio) {
    public SlotHorario {
        Objects.requireNonNull(data, "A data do slot e obrigatoria.");
        if (horaInicio < 0 || horaInicio > 23) {
            throw new DominioException("A hora de inicio do slot deve estar entre 0 e 23.");
        }
    }

    @Override
    public String toString() {
        return String.format("%s %02d:00-%02d:00", data, horaInicio, (horaInicio + 1) % 24);
    }
}
