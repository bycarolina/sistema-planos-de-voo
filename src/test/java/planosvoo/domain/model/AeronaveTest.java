
package planosvoo.domain.model;

import static org.junit.jupiter.api.Assertions.*;

import java.time.LocalDateTime;

import org.junit.jupiter.api.Test;

class AeronaveTest {

    private final LocalDateTime inicio =
        LocalDateTime.of(2026, 10, 20, 2, 0);

    private final LocalDateTime fim =
        LocalDateTime.of(2026, 10, 20, 3, 0);

    @Test
    void particularDeveAceitarAltitudePermitida() {
        Aeronave aeronave = new AeronaveParticular(
            "PT-ABC", 300, 1000, "Oficina A"
        );

        assertTrue(aeronave.podeOperar(25000, inicio, fim));
        assertFalse(aeronave.podeOperar(28000, inicio, fim));
    }

    @Test
    void passageirosDevemVoarAcimaDe28000Pes() {
        Aeronave aeronave = new AeronavePassageiros(
            "PR-XYZ", 800, 4000, "Companhia A", 180
        );

        assertTrue(aeronave.podeOperar(30000, inicio, fim));
        assertFalse(aeronave.podeOperar(27000, inicio, fim));
    }

    @Test
    void cargaDeveRespeitarHorarioNoturno() {
        Aeronave aeronave = new AeronaveCarga(
            "PT-CAR", 600, 3000, "Transportadora A", 20
        );

        assertTrue(aeronave.podeOperar(30000, inicio, fim));

        LocalDateTime fimInvalido =
            LocalDateTime.of(2026, 10, 20, 7, 0);

        assertFalse(
            aeronave.podeOperar(30000, inicio, fimInvalido)
        );
    }

    @Test
    void autonomiaSeguraDeveSer85PorCento() {
        Aeronave aeronave = new AeronaveParticular(
            "PT-DEF", 300, 1000, "Oficina B"
        );

        assertEquals(850.0, aeronave.getAutonomiaSegura(), 0.001);
    }
}
