
package planosvoo.domain.model;

import static org.junit.jupiter.api.Assertions.*;

import java.time.LocalDateTime;
import org.junit.jupiter.api.Test;

class ReservaAeroviaTest {

    private final Aeroporto poa =
        new Aeroporto("POA", "Porto Alegre", 41);

    private final Aeroporto fln =
        new Aeroporto("FLN", "Florianópolis", 16);

    private final Aerovia r1 =
        new Aerovia("R1", poa, fln, 363);

    @Test
    void deveCriarReservaValida() {
        LocalDateTime slot =
            LocalDateTime.of(2026, 10, 20, 8, 0);

        ReservaAerovia reserva = new ReservaAerovia(
            null, 1L, r1, 25000, slot
        );

        assertEquals("R1", reserva.getAerovia().getIdentificador());
        assertEquals(25000, reserva.getAltitude());
        assertEquals(slot, reserva.getInicioSlot());
    }

    @Test
    void deveRejeitarAltitudeInvalida() {
        assertThrows(IllegalArgumentException.class, () ->
            new ReservaAerovia(
                null, 1L, r1, 25500,
                LocalDateTime.of(2026, 10, 20, 8, 0)
            )
        );
    }

    @Test
    void deveRejeitarSlotDesalinhado() {
        assertThrows(IllegalArgumentException.class, () ->
            new ReservaAerovia(
                null, 1L, r1, 25000,
                LocalDateTime.of(2026, 10, 20, 8, 30)
            )
        );
    }
}
