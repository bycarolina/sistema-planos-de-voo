
package planosvoo.domain.services;

import static org.junit.jupiter.api.Assertions.*;

import java.time.LocalDateTime;
import java.util.List;
import org.junit.jupiter.api.Test;

class CalculoSlotsServiceTest {

    private final CalculoSlotsService service =
        new CalculoSlotsService();

    @Test
    void deveOcuparTodosOsSlotsAtingidos() {
        LocalDateTime inicio =
            LocalDateTime.of(2026, 10, 20, 8, 20);

        LocalDateTime fim =
            LocalDateTime.of(2026, 10, 20, 10, 15);

        assertEquals(
            List.of(
                LocalDateTime.of(2026, 10, 20, 8, 0),
                LocalDateTime.of(2026, 10, 20, 9, 0),
                LocalDateTime.of(2026, 10, 20, 10, 0)
            ),
            service.calcular(inicio, fim)
        );
    }

    @Test
    void terminoExatoNaoDeveOcuparProximoSlot() {
        LocalDateTime inicio =
            LocalDateTime.of(2026, 10, 20, 8, 20);

        LocalDateTime fim =
            LocalDateTime.of(2026, 10, 20, 9, 0);

        assertEquals(
            List.of(LocalDateTime.of(2026, 10, 20, 8, 0)),
            service.calcular(inicio, fim)
        );
    }

    @Test
    void deveCalcularSlotsAtravessandoMeiaNoite() {
        LocalDateTime inicio =
            LocalDateTime.of(2026, 10, 20, 23, 30);

        LocalDateTime fim =
            LocalDateTime.of(2026, 10, 21, 1, 15);

        assertEquals(
            List.of(
                LocalDateTime.of(2026, 10, 20, 23, 0),
                LocalDateTime.of(2026, 10, 21, 0, 0),
                LocalDateTime.of(2026, 10, 21, 1, 0)
            ),
            service.calcular(inicio, fim)
        );
    }

    @Test
    void deveRejeitarIntervaloInvalido() {
        LocalDateTime inicio =
            LocalDateTime.of(2026, 10, 20, 10, 0);

        assertThrows(
            IllegalArgumentException.class,
            () -> service.calcular(inicio, inicio)
        );
    }
}
