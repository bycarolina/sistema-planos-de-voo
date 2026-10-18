
package planosvoo.domain.services;

import static org.junit.jupiter.api.Assertions.*;

import java.time.LocalDateTime;
import org.junit.jupiter.api.Test;

import planosvoo.domain.model.*;

class ValidacaoPercursoServiceTest {

    private final Aeroporto poa =
        new Aeroporto("POA", "Porto Alegre", 41);

    private final Aeroporto fln =
        new Aeroporto("FLN", "Florianópolis", 16);

    private final Aeroporto cwb =
        new Aeroporto("CWB", "Curitiba", 26);

    private final Aeronave aeronave =
        new AeronaveParticular("PT-ABC", 300, 1000, "Oficina A");

    private final Piloto piloto = new Piloto(1L, "Ana Silva");

    private final LocalDateTime partida =
        LocalDateTime.of(2026, 10, 20, 8, 0);

    private PlanoDeVoo criarPlano() {
        return new PlanoDeVoo(
            1L, piloto, aeronave, poa, cwb, partida
        );
    }

    private Trecho criarPrimeiroTrecho() {
        Aerovia r1 = new Aerovia("R1", poa, fln, 363);

        return new Trecho(
            r1, 25000, partida,
            TipoPassagem.SOBREVOO, null, aeronave
        );
    }

    @Test
    void deveAceitarPercursoValido() {
        PlanoDeVoo plano = criarPlano();
        Trecho primeiro = criarPrimeiroTrecho();

        Aerovia r4 = new Aerovia("R4", fln, cwb, 245);

        Trecho segundo = new Trecho(
            r4,
            25000,
            primeiro.getHorarioChegada(),
            TipoPassagem.POUSO,
            new Pouso(2, 30),
            aeronave
        );

        plano.adicionarTrecho(primeiro);
        plano.adicionarTrecho(segundo);

        ValidacaoPercursoService service =
            new ValidacaoPercursoService();

        assertTrue(service.validar(plano).isEmpty());
    }

    @Test
    void deveRejeitarPlanoSemTrechos() {
        PlanoDeVoo plano = criarPlano();

        ValidacaoPercursoService service =
            new ValidacaoPercursoService();

        assertFalse(service.validar(plano).isEmpty());
    }

    @Test
    void deveRejeitarPercursoDesconectado() {
        PlanoDeVoo plano = criarPlano();
        Trecho primeiro = criarPrimeiroTrecho();

        Aerovia r6 = new Aerovia("R6", cwb, fln, 360);

        Trecho segundo = new Trecho(
            r6,
            25000,
            primeiro.getHorarioChegada(),
            TipoPassagem.POUSO,
            new Pouso(2, 30),
            aeronave
        );

        plano.adicionarTrecho(primeiro);
        plano.adicionarTrecho(segundo);

        ValidacaoPercursoService service =
            new ValidacaoPercursoService();

        assertTrue(
            service.validar(plano).stream().anyMatch(
                erro -> erro.contains("continuidade")
            )
        );
    }

    @Test
    void deveRejeitarDestinoFinalSemPouso() {
        PlanoDeVoo plano = criarPlano();
        Trecho primeiro = criarPrimeiroTrecho();

        Aerovia r4 = new Aerovia("R4", fln, cwb, 245);

        Trecho segundo = new Trecho(
            r4,
            25000,
            primeiro.getHorarioChegada(),
            TipoPassagem.SOBREVOO,
            null,
            aeronave
        );

        plano.adicionarTrecho(primeiro);
        plano.adicionarTrecho(segundo);

        ValidacaoPercursoService service =
            new ValidacaoPercursoService();

        assertTrue(
            service.validar(plano).stream().anyMatch(
                erro -> erro.contains("pouso")
            )
        );
    }

    @Test
    void deveRejeitarHorarioInconsistente() {
        PlanoDeVoo plano = criarPlano();
        Trecho primeiro = criarPrimeiroTrecho();

        Aerovia r4 = new Aerovia("R4", fln, cwb, 245);

        Trecho segundo = new Trecho(
            r4,
            25000,
            primeiro.getHorarioChegada().plusMinutes(15),
            TipoPassagem.POUSO,
            new Pouso(2, 30),
            aeronave
        );

        plano.adicionarTrecho(primeiro);
        plano.adicionarTrecho(segundo);

        ValidacaoPercursoService service =
            new ValidacaoPercursoService();

        assertTrue(
            service.validar(plano).stream().anyMatch(
                erro -> erro.contains("horário")
            )
        );
    }
}
