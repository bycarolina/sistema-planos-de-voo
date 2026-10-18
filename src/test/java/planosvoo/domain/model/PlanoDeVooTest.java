
package planosvoo.domain.model;

import static org.junit.jupiter.api.Assertions.*;

import java.time.LocalDateTime;
import org.junit.jupiter.api.Test;

class PlanoDeVooTest {

    private PlanoDeVoo criarPlano() {
        Piloto piloto = new Piloto(1L, "Ana Silva");

        Aeronave aeronave = new AeronaveParticular(
            "PT-ABC", 300, 1000, "Oficina A"
        );

        Aeroporto origem =
            new Aeroporto("POA", "Porto Alegre", 41);

        Aeroporto destino =
            new Aeroporto("FLN", "Florianópolis", 16);

        return new PlanoDeVoo(
            1L,
            piloto,
            aeronave,
            origem,
            destino,
            LocalDateTime.of(2026, 10, 20, 8, 0)
        );
    }

    @Test
    void novoPlanoDeveComecarEmEdicao() {
        PlanoDeVoo plano = criarPlano();

        assertEquals(
            SituacaoPlano.EM_EDICAO,
            plano.getSituacao()
        );
    }

    @Test
    void planoEmEdicaoPodeSerAbandonado() {
        PlanoDeVoo plano = criarPlano();

        plano.abandonar();

        assertEquals(
            SituacaoPlano.ABANDONADO,
            plano.getSituacao()
        );
    }

    @Test
    void planoAprovadoNaoPodeSerAlterado() {
        PlanoDeVoo plano = criarPlano();

        plano.aprovar();

        assertThrows(IllegalStateException.class, () ->
            plano.substituirPercurso(java.util.List.of())
        );
    }

    @Test
    void planoAprovadoPodeSerCanceladoAntesDaPartida() {
        PlanoDeVoo plano = criarPlano();

        plano.aprovar();
        plano.cancelar(LocalDateTime.of(2026, 10, 19, 12, 0));

        assertEquals(
            SituacaoPlano.CANCELADO,
            plano.getSituacao()
        );
    }

    @Test
    void planoNaoPodeSerCanceladoAposPartida() {
        PlanoDeVoo plano = criarPlano();

        plano.aprovar();

        assertThrows(IllegalStateException.class, () ->
            plano.cancelar(LocalDateTime.of(2026, 10, 20, 9, 0))
        );
    }
}
