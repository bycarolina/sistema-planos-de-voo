
package planosvoo.domain.model;

import static org.junit.jupiter.api.Assertions.*;

import java.time.LocalDateTime;
import org.junit.jupiter.api.Test;

class ReservaVagaTest {

    private final Aeroporto poa =
        new Aeroporto("POA", "Porto Alegre", 41);

    @Test
    void deveCriarReservaValida() {
        LocalDateTime slot =
            LocalDateTime.of(2026, 10, 20, 9, 0);

        ReservaVaga reserva = new ReservaVaga(
            null, 1L, poa, 10, slot
        );

        assertEquals("POA", reserva.getAeroporto().getCodigo());
        assertEquals(10, reserva.getNumeroVaga());
        assertEquals(slot, reserva.getInicioSlot());
    }

    @Test
    void deveRejeitarVagaAcimaDaCapacidade() {
        assertThrows(IllegalArgumentException.class, () ->
            new ReservaVaga(
                null, 1L, poa, 42,
                LocalDateTime.of(2026, 10, 20, 9, 0)
            )
        );
    }

    @Test
    void deveRejeitarVagaZero() {
        assertThrows(IllegalArgumentException.class, () ->
            new ReservaVaga(
                null, 1L, poa, 0,
                LocalDateTime.of(2026, 10, 20, 9, 0)
            )
        );
    }

    @Test
    void deveRejeitarSlotDesalinhado() {
        assertThrows(IllegalArgumentException.class, () ->
            new ReservaVaga(
                null, 1L, poa, 10,
                LocalDateTime.of(2026, 10, 20, 9, 15)
            )
        );
    }
}
