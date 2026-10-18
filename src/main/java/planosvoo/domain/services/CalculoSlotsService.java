
package planosvoo.domain.services;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;

public class CalculoSlotsService {

    public List<LocalDateTime> calcular(
        LocalDateTime inicio,
        LocalDateTime fim
    ) {
        if (inicio == null || fim == null) {
            throw new IllegalArgumentException(
                "Os horários de início e fim são obrigatórios."
            );
        }

        if (!fim.isAfter(inicio)) {
            throw new IllegalArgumentException(
                "O horário final deve ser posterior ao inicial."
            );
        }

        List<LocalDateTime> slots = new ArrayList<>();

        LocalDateTime slotAtual =
            inicio.truncatedTo(ChronoUnit.HOURS);

        while (slotAtual.isBefore(fim)) {
            slots.add(slotAtual);
            slotAtual = slotAtual.plusHours(1);
        }

        return slots;
    }
}
