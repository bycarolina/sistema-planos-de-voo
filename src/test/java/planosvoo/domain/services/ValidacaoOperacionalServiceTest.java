
package planosvoo.domain.services;

import static org.junit.jupiter.api.Assertions.*;

import java.time.LocalDateTime;
import org.junit.jupiter.api.Test;

import planosvoo.domain.model.*;

class ValidacaoOperacionalServiceTest {

    private final Aeroporto poa =
        new Aeroporto("POA", "Porto Alegre", 41);

    private final Aeroporto fln =
        new Aeroporto("FLN", "Florianópolis", 16);

    private final Aeroporto cwb =
        new Aeroporto("CWB", "Curitiba", 26);

    private final Piloto piloto =
        new Piloto(1L, "Ana Silva");

    private PlanoDeVoo criarPlano(
        Aeronave aeronave,
        LocalDateTime partida
    ) {
        return new PlanoDeVoo(
            1L, piloto, aeronave, poa, cwb, partida
        );
    }

    private Trecho criarTrecho(
        Aerovia aerovia,
        Aeronave aeronave,
        int altitude,
        LocalDateTime entrada,
        TipoPassagem passagem
    ) {
        Pouso pouso = passagem == TipoPassagem.POUSO
            ? new Pouso(1, 30)
            : null;

        return new Trecho(
            aerovia, altitude, entrada,
            passagem, pouso, aeronave
        );
    }

    @Test
    void deveAceitarPercursoDentroDaAutonomia() {
        Aeronave aeronave = new AeronaveParticular(
            "PT-ABC", 300, 1000, "Oficina A"
        );

        PlanoDeVoo plano = criarPlano(
            aeronave, LocalDateTime.of(2026, 10, 20, 8, 0)
        );

        Aerovia r1 = new Aerovia("R1", poa, fln, 363);

        plano.adicionarTrecho(criarTrecho(
            r1, aeronave, 25000,
            plano.getDataHoraPartida(),
            TipoPassagem.POUSO
        ));

        assertTrue(
            new ValidacaoOperacionalService()
                .validar(plano).isEmpty()
        );
    }

    @Test
    void deveRejeitarTrechoAcimaDaAutonomiaSegura() {
        Aeronave aeronave = new AeronaveParticular(
            "PT-ABC", 300, 1000, "Oficina A"
        );

        PlanoDeVoo plano = criarPlano(
            aeronave, LocalDateTime.of(2026, 10, 20, 8, 0)
        );

        Aerovia r2 = new Aerovia(
            "R2", poa,
            new Aeroporto("GRU", "Guarulhos", 115),
            865
        );

        plano.adicionarTrecho(criarTrecho(
            r2, aeronave, 25000,
            plano.getDataHoraPartida(),
            TipoPassagem.POUSO
        ));

        assertTrue(
            new ValidacaoOperacionalService()
                .validar(plano).stream()
                .anyMatch(erro -> erro.contains("autonomia"))
        );
    }

    @Test
    void pousoIntermediarioDeveReiniciarAutonomia() {
        Aeronave aeronave = new AeronaveParticular(
            "PT-ABC", 300, 500, "Oficina A"
        );

        PlanoDeVoo plano = criarPlano(
            aeronave, LocalDateTime.of(2026, 10, 20, 8, 0)
        );

        Aerovia r1 = new Aerovia("R1", poa, fln, 363);
        Aerovia r4 = new Aerovia("R4", fln, cwb, 245);

        Trecho primeiro = criarTrecho(
            r1, aeronave, 25000,
            plano.getDataHoraPartida(),
            TipoPassagem.POUSO
        );

        Trecho segundo = criarTrecho(
            r4, aeronave, 25000,
            primeiro.getHorarioSaidaAeroporto(),
            TipoPassagem.POUSO
        );

        plano.adicionarTrecho(primeiro);
        plano.adicionarTrecho(segundo);

        assertTrue(
            new ValidacaoOperacionalService()
                .validar(plano).isEmpty()
        );
    }

    @Test
    void sobrevooNaoDeveReiniciarAutonomia() {
        Aeronave aeronave = new AeronaveParticular(
            "PT-ABC", 300, 500, "Oficina A"
        );

        PlanoDeVoo plano = criarPlano(
            aeronave, LocalDateTime.of(2026, 10, 20, 8, 0)
        );

        Aerovia r1 = new Aerovia("R1", poa, fln, 363);
        Aerovia r4 = new Aerovia("R4", fln, cwb, 245);

        Trecho primeiro = criarTrecho(
            r1, aeronave, 25000,
            plano.getDataHoraPartida(),
            TipoPassagem.SOBREVOO
        );

        Trecho segundo = criarTrecho(
            r4, aeronave, 25000,
            primeiro.getHorarioChegada(),
            TipoPassagem.POUSO
        );

        plano.adicionarTrecho(primeiro);
        plano.adicionarTrecho(segundo);

        assertTrue(
            new ValidacaoOperacionalService()
                .validar(plano).stream()
                .anyMatch(erro -> erro.contains("autonomia"))
        );
    }

    @Test
    void deveRejeitarCargaForaDoHorarioPermitido() {
        Aeronave aeronave = new AeronaveCarga(
            "PT-CAR", 600, 3000, "Transportadora A", 20
        );

        PlanoDeVoo plano = criarPlano(
            aeronave, LocalDateTime.of(2026, 10, 20, 7, 0)
        );

        Aerovia r1 = new Aerovia("R1", poa, fln, 363);

        plano.adicionarTrecho(criarTrecho(
            r1, aeronave, 30000,
            plano.getDataHoraPartida(),
            TipoPassagem.POUSO
        ));

        assertTrue(
            new ValidacaoOperacionalService()
                .validar(plano).stream()
                .anyMatch(erro -> erro.contains("restrições operacionais"))
        );
    }
}
