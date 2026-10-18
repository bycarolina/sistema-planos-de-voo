
package planosvoo.domain.model;

import static org.junit.jupiter.api.Assertions.*;

import java.time.LocalDateTime;
import org.junit.jupiter.api.Test;

class TrechoTest {

    private final Aeroporto poa =
        new Aeroporto("POA", "Porto Alegre", 41);

    private final Aeroporto fln =
        new Aeroporto("FLN", "Florianópolis", 16);

    private final Aerovia aerovia =
        new Aerovia("R1", poa, fln, 363);

    private final Aeronave aeronave =
        new AeronaveParticular("PT-ABC", 300, 1000, "Oficina A");

    private final LocalDateTime partida =
        LocalDateTime.of(2026, 10, 20, 8, 0);

    @Test
    void deveCalcularHorarioDeChegada() {
        Trecho trecho = new Trecho(
            aerovia, 25000, partida,
            TipoPassagem.SOBREVOO, null, aeronave
        );

        // 363 km / 300 km/h = 1h 12min 36s
        assertEquals(
            LocalDateTime.of(2026, 10, 20, 9, 12, 36),
            trecho.getHorarioChegada()
        );
    }

    @Test
    void pousoDeveConsiderarTempoDePermanencia() {
        Trecho trecho = new Trecho(
            aerovia, 25000, partida,
            TipoPassagem.POUSO, new Pouso(3, 45), aeronave
        );

        assertEquals(
            LocalDateTime.of(2026, 10, 20, 9, 57, 36),
            trecho.getHorarioSaidaAeroporto()
        );
    }

    @Test
    void pousoSemDadosDeveSerRejeitado() {
        assertThrows(IllegalArgumentException.class, () ->
            new Trecho(
                aerovia, 25000, partida,
                TipoPassagem.POUSO, null, aeronave
            )
        );
    }

    @Test
    void sobrevooComPousoDeveSerRejeitado() {
        assertThrows(IllegalArgumentException.class, () ->
            new Trecho(
                aerovia, 25000, partida,
                TipoPassagem.SOBREVOO,
                new Pouso(1, 30), aeronave
            )
        );
    }
}
