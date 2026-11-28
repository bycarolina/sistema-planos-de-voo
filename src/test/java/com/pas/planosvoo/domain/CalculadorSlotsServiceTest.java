package com.pas.planosvoo.domain;

import static org.junit.jupiter.api.Assertions.*;

import com.pas.planosvoo.domain.service.CalculadorSlotsService;
import com.pas.planosvoo.domain.vo.SlotHorario;
import java.time.LocalDate;
import java.util.List;
import org.junit.jupiter.api.Test;

class CalculadorSlotsServiceTest {

    private final CalculadorSlotsService service = new CalculadorSlotsService();

    @Test
    void deveCalcularSlotsDeAeroviaConformeExemploDoEnunciado() {
        LocalDate data = LocalDate.of(2026, 12, 15);
        List<SlotHorario> slots = service.calcularSlots(
                data.atTime(15, 52),
                data.atTime(17, 7)
        );

        assertEquals(3, slots.size());
        assertEquals(new SlotHorario(data, 15), slots.get(0));
        assertEquals(new SlotHorario(data, 16), slots.get(1));
        assertEquals(new SlotHorario(data, 17), slots.get(2));
    }

    @Test
    void deveCalcularSlotsDeVagaConformeExemploDoEnunciado() {
        LocalDate data = LocalDate.of(2026, 12, 15);
        List<SlotHorario> slots = service.calcularSlots(
                data.atTime(15, 50),
                data.atTime(16, 10)
        );

        assertEquals(2, slots.size());
        assertEquals(new SlotHorario(data, 15), slots.get(0));
        assertEquals(new SlotHorario(data, 16), slots.get(1));
    }
}
